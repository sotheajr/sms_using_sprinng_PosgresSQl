package com.school.attendance;

import com.school.attendance.dto.AbsentStudentDto;
import com.school.attendance.dto.DailyAttendanceDto;
import com.school.attendance.dto.MonthlySummaryDto;
import com.school.attendance.dto.SaveAttendanceRequest;
import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller សម្រាប់គ្រប់គ្រងវត្តមានសិស្ស (Attendance Controller)
 */
@RestController
@RequestMapping("/api/attendance")
@Tag(name = "Attendance Management", description = "កត់ត្រាវត្តមានប្រចាំថ្ងៃ របាយការណ៍សរុបប្រចាំខែ និងបញ្ជីសិស្សអវត្តមាន")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ទាញយកទិន្នន័យវត្តមានប្រចាំថ្ងៃសម្រាប់ថ្នាក់រៀន")
    public ResponseEntity<ApiResponse<DailyAttendanceDto>> getDailyAttendance(
            @RequestParam Long classId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        List<String> roles = extractRoles(userDetails);
        DailyAttendanceDto dto = attendanceService.getDailyAttendance(classId, date, username, roles);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យវត្តមានប្រចាំថ្ងៃជោគជ័យ", dto));
    }

    @PostMapping("/daily")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "កត់ត្រា ឬកែប្រែវត្តមានប្រចាំថ្ងៃ")
    public ResponseEntity<ApiResponse<DailyAttendanceDto>> saveAttendance(
            @Valid @RequestBody SaveAttendanceRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        List<String> roles = extractRoles(userDetails);
        String clientIp = servletRequest.getRemoteAddr();
        DailyAttendanceDto dto = attendanceService.saveAttendance(request, username, roles, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("បានកត់ត្រាវត្តមានសិស្សជោគជ័យ", dto));
    }

    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ទាញយករាយការណ៍សរុបវត្តមានប្រចាំខែតាមថ្នាក់រៀន")
    public ResponseEntity<ApiResponse<MonthlySummaryDto>> getMonthlySummary(
            @RequestParam Long classId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        MonthlySummaryDto summary = attendanceService.getMonthlySummary(classId, year, month);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយករបាយការណ៍សរុបវត្តមានប្រចាំខែជោគជ័យ", summary));
    }

    @GetMapping("/absent")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីសិស្សអវត្តមាន")
    public ResponseEntity<ApiResponse<List<AbsentStudentDto>>> getAbsentList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long classId
    ) {
        List<AbsentStudentDto> list = attendanceService.getAbsentList(startDate, endDate, classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសិស្សអវត្តមានជោគជ័យ", list));
    }

    @GetMapping("/export/monthly")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "នាំចេញរបាយការណ៍វត្តមានប្រចាំខែជាឯកសារ Excel")
    public ResponseEntity<byte[]> exportMonthlyToExcel(
            @RequestParam Long classId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        byte[] excelData = attendanceService.exportMonthlyToExcel(classId, year, month);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"attendance_" + month + "_" + year + ".xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }

    @GetMapping("/today-percentage")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ទាញយកភាគរយវត្តមានសរុបថ្ងៃនេះ")
    public ResponseEntity<ApiResponse<Long>> getTodayAttendancePercentage() {
        long pct = attendanceService.getTodayAttendancePercentage();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកភាគរយវត្តមានជោគជ័យ", pct));
    }

    private List<String> extractRoles(UserDetails userDetails) {
        if (userDetails == null || userDetails.getAuthorities() == null) {
            return Collections.emptyList();
        }
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }
}
