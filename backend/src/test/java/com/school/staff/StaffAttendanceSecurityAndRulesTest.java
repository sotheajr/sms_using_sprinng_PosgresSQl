package com.school.staff;

import com.school.auth.LoginRequest;
import com.school.staff.attendance.CreateStaffLeaveRequest;
import com.school.staff.attendance.SaveDailyAttendanceRequest;
import com.school.staff.attendance.StaffAttendanceRecordItem;
import org.junit.jupiter.api.condition.DisabledIf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisabledIf("integrationDisabled")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class StaffAttendanceSecurityAndRulesTest {

    static boolean integrationDisabled() {
        return !"true".equals(System.getProperty("sms.integration.enabled"));
    }

    @Autowired
    private TestRestTemplate restTemplate;

    private String loginAndGetToken(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);

        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map data = (Map) response.getBody().get("data");
            if (data != null && data.containsKey("accessToken")) {
                return (String) data.get("accessToken");
            }
        }
        return null;
    }

    @Test
    @DisplayName("Security: TEACHER gets 403 Forbidden on Staff Attendance APIs")
    void teacherCannotAccessStaffAttendance() {
        String teacherToken = loginAndGetToken("teacher.chenda", "Teacher@123");
        assertThat(teacherToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/staff-attendance/daily-board?branchId=1",
                HttpMethod.GET,
                entity,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Checklist A #1 & LATE rule: Save attendance with checkIn after 08:00 becomes LATE")
    void saveAttendanceMarksLateAutomatically() {
        String dirToken = loginAndGetToken("director", "Director@123");
        assertThat(dirToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(dirToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        LocalDate testDate = LocalDate.now();

        StaffAttendanceRecordItem record = new StaffAttendanceRecordItem();
        record.setStaffId(1L);
        record.setStatus("PRESENT");
        record.setCheckIn("08:20"); // After 08:00 -> must become LATE
        record.setCheckOut("17:00");
        record.setNote("មកយឺត ២០ នាទី");

        SaveDailyAttendanceRequest req = new SaveDailyAttendanceRequest();
        req.setBranchId(1L);
        req.setAttendanceDate(testDate);
        req.setRecords(Collections.singletonList(record));

        HttpEntity<SaveDailyAttendanceRequest> entity = new HttpEntity<>(req, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/staff-attendance/daily-board",
                entity,
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map body = response.getBody();
        assertThat(body).isNotNull();
        List data = (List) body.get("data");
        assertThat(data).isNotEmpty();

        Map firstItem = (Map) data.get(0);
        assertThat(firstItem.get("status")).isEqualTo("LATE");
    }

    @Test
    @DisplayName("Checklist A #2: Approved leave automatically marks LEAVE on those dates")
    void approvedLeaveMarksAttendanceLeave() {
        String dirToken = loginAndGetToken("director", "Director@123");
        assertThat(dirToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(dirToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        LocalDate leaveStart = LocalDate.now().plusDays(10);
        LocalDate leaveEnd = leaveStart.plusDays(2);

        CreateStaffLeaveRequest leaveReq = new CreateStaffLeaveRequest();
        leaveReq.setStaffId(1L);
        leaveReq.setLeaveType("ANNUAL");
        leaveReq.setStartDate(leaveStart);
        leaveReq.setEndDate(leaveEnd);
        leaveReq.setReason("សម្រាកប្រចាំឆ្នាំ");
        leaveReq.setBranchId(1L);

        HttpEntity<CreateStaffLeaveRequest> entity = new HttpEntity<>(leaveReq, headers);
        ResponseEntity<Map> createRes = restTemplate.postForEntity(
                "/api/staff-attendance/leaves",
                entity,
                Map.class
        );
        assertThat(createRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map leaveData = (Map) createRes.getBody().get("data");
        Long leaveId = ((Number) leaveData.get("id")).longValue();

        // Approve leave
        ResponseEntity<Map> approveRes = restTemplate.exchange(
                "/api/staff-attendance/leaves/" + leaveId + "/approve",
                HttpMethod.POST,
                new HttpEntity<>(headers),
                Map.class
        );
        assertThat(approveRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Verify Daily Board on leaveStart shows LEAVE
        ResponseEntity<Map> boardRes = restTemplate.exchange(
                "/api/staff-attendance/daily-board?branchId=1&date=" + leaveStart,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );
        assertThat(boardRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        List boardData = (List) boardRes.getBody().get("data");
        Map staffOne = (Map) boardData.stream()
                .filter(item -> Long.valueOf(1).equals(((Number) ((Map) item).get("staffId")).longValue()))
                .findFirst()
                .orElse(null);

        assertThat(staffOne).isNotNull();
        assertThat(staffOne.get("status")).isEqualTo("LEAVE");
    }
}
