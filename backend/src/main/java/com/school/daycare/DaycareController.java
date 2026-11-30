package com.school.daycare;

import com.school.common.dto.ApiResponse;
import com.school.daycare.dto.*;
import com.school.user.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daycare")
@Tag(name = "សេវាថែទាំកុមារ Day Care (Day Care Services)", description = "APIs គ្រប់គ្រងការចុះឈ្មោះ និងវត្តមាន Check-in/out ប្រចាំថ្ងៃ")
public class DaycareController {

    private final DaycareService daycareService;

    public DaycareController(DaycareService daycareService) {
        this.daycareService = daycareService;
    }

    // ==========================================
    // ១. ការចុះឈ្មោះ Day Care (Enrollments)
    // ==========================================
    @GetMapping("/enrollments")
    @Operation(summary = "ទាញយកបញ្ជីចុះឈ្មោះ Day Care ទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<DaycareEnrollmentDto>>> getEnrollments(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly
    ) {
        List<DaycareEnrollmentDto> list = activeOnly
                ? daycareService.getActiveEnrollments()
                : daycareService.getAllEnrollments();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីចុះឈ្មោះ Day Care ជោគជ័យ", list));
    }

    @PostMapping("/enrollments")
    @Operation(summary = "ចុះឈ្មោះសិស្សចូល Day Care ថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<DaycareEnrollmentDto>> enrollStudent(
            @Valid @RequestBody CreateDaycareEnrollmentRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        DaycareEnrollmentDto created = daycareService.enrollStudent(req, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("ចុះឈ្មោះសិស្សចូល Day Care បានជោគជ័យ", created));
    }

    @PutMapping("/enrollments/{id}/end")
    @Operation(summary = "បញ្ចប់ការចុះឈ្មោះ Day Care របស់សិស្ស")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<DaycareEnrollmentDto>> endEnrollment(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        DaycareEnrollmentDto ended = daycareService.endEnrollment(id, endDate);
        return ResponseEntity.ok(ApiResponse.ok("បានបញ្ចប់ការចុះឈ្មោះ Day Care ជោគជ័យ", ended));
    }

    @DeleteMapping("/enrollments/{id}")
    @Operation(summary = "បោះបង់ការចុះឈ្មោះ Day Care")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancelEnrollment(@PathVariable Long id) {
        daycareService.cancelEnrollment(id);
        return ResponseEntity.ok(ApiResponse.ok("បោះបង់ការចុះឈ្មោះ Day Care ជោគជ័យ", null));
    }

    // ==========================================
    // ២. តារាង Check-in/out ប្រចាំថ្ងៃ (Daily Board & Logs)
    // ==========================================
    @GetMapping("/daily-board")
    @Operation(summary = "ទាញយកតារាង Check-in/out ប្រចាំថ្ងៃ (Daily Board)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<DaycareDailyBoardDto>> getDailyBoard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        DaycareDailyBoardDto board = daycareService.getDailyBoard(date);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកតារាង Check-in/out ជោគជ័យ", board));
    }

    @PostMapping("/logs")
    @Operation(summary = "កត់ត្រា Check-in/out សម្រាប់សិស្សម្នាក់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<DaycareLogDto>> saveLog(
            @Valid @RequestBody SaveDaycareLogRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        DaycareLogDto saved = daycareService.saveLog(req, user);
        return ResponseEntity.ok(ApiResponse.ok("កត់ត្រាវត្តមាន Check-in/out ជោគជ័យ", saved));
    }

    @PostMapping("/logs/batch")
    @Operation(summary = "កត់ត្រា Check-in/out ជាបាច់ (Batch Save)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<DaycareLogDto>>> batchSaveLogs(
            @Valid @RequestBody BatchSaveDaycareLogRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        List<DaycareLogDto> savedList = daycareService.batchSaveLogs(req, user);
        return ResponseEntity.ok(ApiResponse.ok("កត់ត្រាវត្តមាន Day Care ជាក្រុមជោគជ័យ", savedList));
    }

    @GetMapping("/logs/student/{studentId}")
    @Operation(summary = "ទាញយកប្រវត្តិកត់ត្រាវត្តមាន Day Care របស់សិស្ស")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<DaycareLogDto>>> getStudentLogs(@PathVariable Long studentId) {
        List<DaycareLogDto> history = daycareService.getStudentLogHistory(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិកត់ត្រាវត្តមានជោគជ័យ", history));
    }
}
