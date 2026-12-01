package com.school.audit;

import com.school.auth.LoginRequest;
import com.school.common.audit.AuditLog;
import com.school.common.audit.AuditLogRepository;
import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import com.school.user.CreateUserRequest;
import com.school.user.UpdateUserRequest;
import com.school.user.UserDto;
import org.junit.jupiter.api.condition.DisabledIf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisabledIf("integrationDisabled")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class AuditLogSecurityAndAopTest {

    static boolean integrationDisabled() {
        return !"true".equals(System.getProperty("sms.integration.enabled"));
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private AuditLogRepository auditLogRepository;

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
    @DisplayName("Checklist #3: TEACHER gets 403 Forbidden on /api/audit-logs")
    void teacherCannotAccessAuditLogs() {
        String teacherToken = loginAndGetToken("teacher.chenda", "Teacher@123");
        assertThat(teacherToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/audit-logs",
                HttpMethod.GET,
                entity,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("SCHOOL_DIRECTOR and DEVELOPER are allowed on /api/audit-logs")
    void developerCanAccessAuditLogs() {
        String devToken = loginAndGetToken("developer", "Developer@123");
        assertThat(devToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(devToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/audit-logs",
                HttpMethod.GET,
                entity,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Checklist #2: Failed login is recorded as LOGIN_FAILED in AUDIT_LOG")
    void failedLoginIsAudited() {
        String testBadUser = "failed_audit_user_" + System.currentTimeMillis();
        LoginRequest badRequest = new LoginRequest();
        badRequest.setUsername(testBadUser);
        badRequest.setPassword("WrongPassword999!");

        ResponseEntity<Map> failResponse = restTemplate.postForEntity("/api/auth/login", badRequest, Map.class);
        assertThat(failResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // Verify AUDIT_LOG has LOGIN_FAILED
        List<AuditLog> logs = auditLogRepository.findAll();
        boolean found = logs.stream().anyMatch(l ->
                "LOGIN_FAILED".equalsIgnoreCase(l.getAction()) &&
                testBadUser.equalsIgnoreCase(l.getUsername())
        );

        assertThat(found).isTrue();
    }

    @Test
    @DisplayName("Checklist #1: User Create & Update writes AuditLog with old and new JSON values")
    void userCreateAndUpdateWritesAuditLogs() {
        String devToken = loginAndGetToken("developer", "Developer@123");
        assertThat(devToken).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(devToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String testUsername = "audit_aop_" + System.currentTimeMillis();

        CreateUserRequest createReq = new CreateUserRequest();
        createReq.setUsername(testUsername);
        createReq.setPassword("Password@123");
        createReq.setFullNameKh("សាកល្បង AOP");
        createReq.setFullNameEn("Test AOP User");
        createReq.setEmail(testUsername + "@school.com");
        createReq.setRoleCodes(Collections.singleton("TEACHER"));
        createReq.setBranchId(1L);

        HttpEntity<CreateUserRequest> createEntity = new HttpEntity<>(createReq, headers);
        ResponseEntity<Map> createResponse = restTemplate.postForEntity("/api/users", createEntity, Map.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map userData = (Map) createResponse.getBody().get("data");
        Long createdUserId = ((Number) userData.get("id")).longValue();

        // Update the user
        UpdateUserRequest updateReq = new UpdateUserRequest();
        updateReq.setFullNameKh("សាកល្បង AOP កែប្រែ");
        updateReq.setFullNameEn("Test AOP User Updated");
        updateReq.setEmail(testUsername + ".mod@school.com");
        updateReq.setRoleCodes(Collections.singleton("TEACHER"));
        updateReq.setBranchId(1L);

        HttpEntity<UpdateUserRequest> updateEntity = new HttpEntity<>(updateReq, headers);
        ResponseEntity<Map> updateResponse = restTemplate.exchange(
                "/api/users/" + createdUserId,
                HttpMethod.PUT,
                updateEntity,
                Map.class
        );
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Verify in AUDIT_LOG
        List<AuditLog> logs = auditLogRepository.findAll();

        AuditLog createLog = logs.stream()
                .filter(l -> "CREATE".equalsIgnoreCase(l.getAction()) &&
                             String.valueOf(createdUserId).equals(l.getEntityId()) &&
                             "SYS_USER".equalsIgnoreCase(l.getEntityTable()))
                .findFirst()
                .orElse(null);

        AuditLog updateLog = logs.stream()
                .filter(l -> "UPDATE".equalsIgnoreCase(l.getAction()) &&
                             String.valueOf(createdUserId).equals(l.getEntityId()) &&
                             "SYS_USER".equalsIgnoreCase(l.getEntityTable()))
                .findFirst()
                .orElse(null);

        assertThat(createLog).isNotNull();
        assertThat(createLog.getNewValue()).isNotNull().contains(testUsername);

        assertThat(updateLog).isNotNull();
        assertThat(updateLog.getOldValue()).isNotNull().contains(testUsername);
        assertThat(updateLog.getNewValue()).isNotNull().contains(testUsername + ".mod@school.com");
    }
}
