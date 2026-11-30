package com.school.lab;

import com.school.common.dto.ApiResponse;
import com.school.lab.dto.*;
import com.school.user.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/lab")
@Tag(name = "គ្រប់គ្រងបន្ទប់កុំព្យូទ័រ (Computer Lab Management)", description = "APIs សម្រាប់គ្រប់គ្រងកុំព្យូទ័រ ការកក់បន្ទប់កុំព្យូទ័រ កំណត់ត្រាប្រើប្រាស់ និងបញ្ហាបច្ចេកទេស")
public class LabController {

    private final LabService labService;

    public LabController(LabService labService) {
        this.labService = labService;
    }

    // -------------------------------------------------------------------------
    // Computers
    // -------------------------------------------------------------------------

    @GetMapping("/computers")
    @Operation(summary = "ទាញយកបញ្ជីកុំព្យូទ័រទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<ComputerDto>>> getAllComputers(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកុំព្យូទ័រជោគជ័យ", labService.getAllComputers(branchId)));
    }

    @GetMapping("/computers/room/{roomId}")
    @Operation(summary = "ទាញយកបញ្ជីកុំព្យូទ័រតាមបន្ទប់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<ComputerDto>>> getComputersByRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកុំព្យូទ័រតាមបន្ទប់ជោគជ័យ", labService.getComputersByRoom(roomId)));
    }

    @PostMapping("/computers")
    @Operation(summary = "បន្ថែមម៉ាស៊ីនកុំព្យូទ័រថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER')")
    public ResponseEntity<ApiResponse<ComputerDto>> createComputer(
            @Valid @RequestBody CreateComputerRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("បន្ថែមម៉ាស៊ីនកុំព្យូទ័រជោគជ័យ", labService.createComputer(req, branchId, user)));
    }

    // -------------------------------------------------------------------------
    // Bookings
    // -------------------------------------------------------------------------

    @GetMapping("/bookings")
    @Operation(summary = "ទាញយកបញ្ជីកក់បន្ទប់កុំព្យូទ័រទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<LabBookingDto>>> getAllBookings(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកក់បន្ទប់ជោគជ័យ", labService.getAllBookings(branchId)));
    }

    @GetMapping("/bookings/by-date")
    @Operation(summary = "ទាញយកបញ្ជីកក់បន្ទប់តាមបន្ទប់ និងកាលបរិច្ឆេទ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<LabBookingDto>>> getBookingsByRoomAndDate(
            @RequestParam(required = false) Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកក់បន្ទប់ជោគជ័យ", labService.getBookingsByRoomAndDate(roomId, date)));
    }

    @PostMapping("/bookings")
    @Operation(summary = "កក់បន្ទប់កុំព្យូទ័រ (ផ្ទៀងផ្ទាត់មិនឱ្យជាន់ម៉ោងរៀនក្នុងកាលវិភាគ ឬជាន់ការកក់ដទៃ)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<LabBookingDto>> createBooking(
            @Valid @RequestBody CreateLabBookingRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("កក់បន្ទប់កុំព្យូទ័របានជោគជ័យ", labService.createBooking(req, branchId, user)));
    }

    @PutMapping("/bookings/{id}/cancel")
    @Operation(summary = "លុបចោលការកក់បន្ទប់កុំព្យូទ័រ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<LabBookingDto>> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("លុបចោលការកក់បន្ទប់ជោគជ័យ", labService.cancelBooking(id, user)));
    }

    // -------------------------------------------------------------------------
    // Usage Logs
    // -------------------------------------------------------------------------

    @GetMapping("/usage-logs")
    @Operation(summary = "ទាញយកកំណត់ត្រាការប្រើប្រាស់បន្ទប់កុំព្យូទ័រ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<LabUsageLogDto>>> getAllUsageLogs(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកំណត់ត្រាប្រើប្រាស់ជោគជ័យ", labService.getAllUsageLogs(branchId)));
    }

    @PostMapping("/usage-logs")
    @Operation(summary = "កត់ត្រាការប្រើប្រាស់បន្ទប់កុំព្យូទ័រថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER')")
    public ResponseEntity<ApiResponse<LabUsageLogDto>> createUsageLog(
            @Valid @RequestBody CreateLabUsageLogRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("កត់ត្រាការប្រើប្រាស់ជោគជ័យ", labService.createUsageLog(req, branchId, user)));
    }

    // -------------------------------------------------------------------------
    // Issues
    // -------------------------------------------------------------------------

    @GetMapping("/issues")
    @Operation(summary = "ទាញយកបញ្ជីបញ្ហាបច្ចេកទេសកុំព្យូទ័រ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<LabIssueDto>>> getAllIssues(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីបញ្ហាបច្ចេកទេសជោគជ័យ", labService.getAllIssues(branchId)));
    }

    @PostMapping("/issues")
    @Operation(summary = "រាយការណ៍បញ្ហាបច្ចេកទេសកុំព្យូទ័រថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER', 'TEACHER')")
    public ResponseEntity<ApiResponse<LabIssueDto>> createIssue(
            @Valid @RequestBody CreateLabIssueRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("រាយការណ៍បញ្ហាបច្ចេកទេសជោគជ័យ", labService.createIssue(req, branchId, user)));
    }

    @PutMapping("/issues/{id}/resolve")
    @Operation(summary = "ដោះស្រាយបញ្ហាបច្ចេកទេសកុំព្យូទ័រ (ប្តូរស្ថានភាពម៉ាស៊ីនត្រឡប់មក AVAILABLE វិញ)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'IT_LAB_MANAGER')")
    public ResponseEntity<ApiResponse<LabIssueDto>> resolveIssue(
            @PathVariable Long id,
            @Valid @RequestBody ResolveLabIssueRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ដោះស្រាយបញ្ហាបច្ចេកទេសជោគជ័យ", labService.resolveIssue(id, req, user)));
    }
}
