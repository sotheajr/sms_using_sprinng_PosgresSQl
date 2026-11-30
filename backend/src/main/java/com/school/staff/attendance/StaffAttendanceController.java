package com.school.staff.attendance;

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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/staff-attendance")
@Tag(name = "វត្តមានបុគ្គលិក & ច្បាប់ឈប់សម្រាក (Staff Attendance & Leave)", description = "APIs សម្រាប់កត់ត្រាវត្តមានបុគ្គលិកប្រចាំថ្ងៃ ស្នើសុំច្បាប់ និងរបាយការណ៍សង្ខេបប្រចាំខែ")
public class StaffAttendanceController {

    private final StaffAttendanceService staffAttendanceService;

    public StaffAttendanceController(StaffAttendanceService staffAttendanceService) {
        this.staffAttendanceService = staffAttendanceService;
    }

    /**
     * ១. ទាញយកតារាងចុះវត្តមានប្រចាំថ្ងៃ (Daily Board)
     */
    @GetMapping("/daily-board")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ទាញយកតារាងវត្តមានប្រចាំថ្ងៃ", description = "ទាញយកបញ្ជីបុគ្គលិកទាំងអស់ក្នុងសាខា និងស្ថានភាពវត្តមានតាមកាលបរិច្ឆេទ")
    public ResponseEntity<ApiResponse<List<StaffDailyBoardItemDto>>> getDailyBoard(
            @RequestParam(required = false, defaultValue = "1") Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate effectiveDate = date != null ? date : LocalDate.now();
        List<StaffDailyBoardItemDto> board = staffAttendanceService.getDailyBoard(branchId, effectiveDate);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកតារាងវត្តមានប្រចាំថ្ងៃជោគជ័យ", board));
    }

    /**
     * ២. រក្សាទុកវត្តមានប្រចាំថ្ងៃ (Save Daily Attendance)
     */
    @PostMapping("/daily-board")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "រក្សាទុកវត្តមានប្រចាំថ្ងៃ", description = "រក្សាទុកស្ថានភាពវត្តមាន ម៉ោងចូល-ចេញ និងកំណត់សម្គាល់សម្រាប់បុគ្គលិក")
    public ResponseEntity<ApiResponse<List<StaffAttendanceDto>>> saveDailyAttendance(
            @RequestBody @Valid SaveDailyAttendanceRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        String clientIp = httpRequest.getRemoteAddr();
        List<StaffAttendanceDto> saved = staffAttendanceService.saveDailyAttendance(request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("រក្សាទុកវត្តមានបុគ្គលិកជោគជ័យ", saved));
    }

    /**
     * ៣. បង្កើតសំណើសុំច្បាប់ (Create Leave Request)
     */
    @PostMapping("/leaves")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតសំណើសុំច្បាប់ឈប់សម្រាក", description = "បង្កើតសំណើសុំច្បាប់ឈប់សម្រាកសម្រាប់បុគ្គលិក")
    public ResponseEntity<ApiResponse<StaffLeaveDto>> createLeaveRequest(
            @RequestBody @Valid CreateStaffLeaveRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        StaffLeaveDto dto = staffAttendanceService.createLeaveRequest(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតសំណើសុំច្បាប់ជោគជ័យ", dto));
    }

    /**
     * ៤. ទាញយកបញ្ជីសំណើសុំច្បាប់ (Get Leave Requests)
     */
    @GetMapping("/leaves")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ទាញយកបញ្ជីច្បាប់ឈប់សម្រាក", description = "ទាញយកបញ្ជីច្បាប់ឈប់សម្រាកតាមសាខា និងស្ថានភាព (PENDING, APPROVED, REJECTED)")
    public ResponseEntity<ApiResponse<List<StaffLeaveDto>>> getLeaveRequests(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String status
    ) {
        List<StaffLeaveDto> leaves = staffAttendanceService.getLeaveRequests(branchId, status);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីច្បាប់ឈប់សម្រាកជោគជ័យ", leaves));
    }

    /**
     * ៥. អនុម័តសំណើសុំច្បាប់ (Approve Leave Request)
     */
    @RequestMapping(value = "/leaves/{id}/approve", method = {RequestMethod.PATCH, RequestMethod.POST})
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "អនុម័តច្បាប់ឈប់សម្រាក", description = "អនុម័តច្បាប់ និងចុះវត្តមាន LEAVE ស្វ័យប្រវត្តតាមកាលបរិច្ឆេទ")
    public ResponseEntity<ApiResponse<StaffLeaveDto>> approveLeave(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String approver = authentication != null ? authentication.getName() : "SYSTEM";
        String clientIp = httpRequest.getRemoteAddr();
        StaffLeaveDto approved = staffAttendanceService.approveLeave(id, approver, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("អនុម័តច្បាប់ឈប់សម្រាកជោគជ័យ និងបានចុះ LEAVE ស្វ័យប្រវត្តិ", approved));
    }

    /**
     * ៦. បដិសេធសំណើសុំច្បាប់ (Reject Leave Request)
     */
    @RequestMapping(value = "/leaves/{id}/reject", method = {RequestMethod.PATCH, RequestMethod.POST})
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បដិសេធច្បាប់ឈប់សម្រាក", description = "បដិសេធសំណើសុំច្បាប់ឈប់សម្រាក")
    public ResponseEntity<ApiResponse<StaffLeaveDto>> rejectLeave(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String approver = authentication != null ? authentication.getName() : "SYSTEM";
        StaffLeaveDto rejected = staffAttendanceService.rejectLeave(id, approver);
        return ResponseEntity.ok(ApiResponse.ok("បដិសេធច្បាប់ឈប់សម្រាកជោគជ័យ", rejected));
    }

    /**
     * ៧. របាយការណ៍សង្ខេបប្រចាំខែ (Monthly Summary)
     */
    @GetMapping("/monthly-summary")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "របាយការណ៍សង្ខេបវត្តមានប្រចាំខែ", description = "ទាញយករបាយការណ៍សង្ខេបវត្តមានបុគ្គលិកតាមខែ និងឆ្នាំ")
    public ResponseEntity<ApiResponse<List<StaffAttendanceMonthlySummaryDto>>> getMonthlySummary(
            @RequestParam(required = false, defaultValue = "1") Long branchId,
            @RequestParam(defaultValue = "2026") int year,
            @RequestParam(defaultValue = "11") int month
    ) {
        List<StaffAttendanceMonthlySummaryDto> summary = staffAttendanceService.getMonthlySummary(branchId, year, month);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយករបាយការណ៍សង្ខេបប្រចាំខែជោគជ័យ", summary));
    }

    /**
     * ៨. នាំចេញ Excel របាយការណ៍សង្ខេបប្រចាំខែ (Export to Excel)
     */
    @GetMapping("/monthly-summary/export/excel")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "Export របាយការណ៍វត្តមានប្រចាំខែជា Excel", description = "ទាញយកឯកសារ Excel (.xlsx) នៃវត្តមានបុគ្គលិកប្រចាំខែ")
    public ResponseEntity<byte[]> exportMonthlySummaryToExcel(
            @RequestParam(required = false, defaultValue = "1") Long branchId,
            @RequestParam(defaultValue = "2026") int year,
            @RequestParam(defaultValue = "11") int month
    ) {
        byte[] excelBytes = staffAttendanceService.exportMonthlySummaryToExcel(branchId, year, month);
        String filename = String.format("staff_attendance_%04d_%02d.xlsx", year, month);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }
}
