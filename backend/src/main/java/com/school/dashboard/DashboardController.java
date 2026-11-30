package com.school.dashboard;

import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "ផ្ទាំងគ្រប់គ្រង (Dashboard)", description = "APIs សម្រាប់ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងតាមតួនាទី (Executive, Teacher, Cashier)")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Smart Summary Endpoint: ជ្រើសរើសទិដ្ឋភាពដោយស្វ័យប្រវត្តិតាមតួនាទីរបស់អ្នកប្រើប្រាស់
     */
    @GetMapping("/summary")
    @Operation(summary = "ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងឆ្លាតវៃតាមតួនាទី")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardSummary(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long academicYearId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        Set<String> roles = userDetails != null ? userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .collect(Collectors.toSet()) : Set.of("DEVELOPER");

        Map<String, Object> responseData = new HashMap<>();

        if (roles.contains("DEVELOPER") || roles.contains("SCHOOL_DIRECTOR") || roles.contains("ACADEMIC_ADMIN")) {
            responseData.put("viewType", "EXECUTIVE");
            responseData.put("data", dashboardService.getExecutiveDashboard(branchId, academicYearId));
        } else if (roles.contains("TEACHER")) {
            responseData.put("viewType", "TEACHER");
            responseData.put("data", dashboardService.getTeacherDashboard(username, branchId, academicYearId));
        } else if (roles.contains("CASHIER") || roles.contains("ACCOUNTANT")) {
            responseData.put("viewType", "CASHIER");
            responseData.put("data", dashboardService.getCashierDashboard(username, branchId));
        } else {
            // Default executive view for other staff
            responseData.put("viewType", "EXECUTIVE");
            responseData.put("data", dashboardService.getExecutiveDashboard(branchId, academicYearId));
        }

        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងជោគជ័យ", responseData));
    }

    @GetMapping("/executive")
    @Operation(summary = "ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងថ្នាក់ដឹកនាំ (Executive Dashboard)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<ExecutiveDashboardDto>> getExecutiveDashboard(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long academicYearId
    ) {
        ExecutiveDashboardDto dto = dashboardService.getExecutiveDashboard(branchId, academicYearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងថ្នាក់ដឹកនាំជោគជ័យ", dto));
    }

    @GetMapping("/teacher")
    @Operation(summary = "ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងគ្រូបង្រៀន (Teacher Dashboard)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TeacherDashboardDto>> getTeacherDashboard(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long academicYearId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        TeacherDashboardDto dto = dashboardService.getTeacherDashboard(username, branchId, academicYearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងគ្រូបង្រៀនជោគជ័យ", dto));
    }

    @GetMapping("/cashier")
    @Operation(summary = "ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងបេឡាធិការ (Cashier Dashboard)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    public ResponseEntity<ApiResponse<CashierDashboardDto>> getCashierDashboard(
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        CashierDashboardDto dto = dashboardService.getCashierDashboard(username, branchId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យផ្ទាំងគ្រប់គ្រងបេឡាជោគជ័យ", dto));
    }
}
