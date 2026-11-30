package com.school.institution.level;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រងកម្រិតសិក្សា និងថ្នាក់រៀន (EduLevel & Grade Controller)
 */
@RestController
@RequestMapping("/api/levels")
@Tag(name = "កម្រិតសិក្សា & ថ្នាក់រៀន (Education Levels & Grades)", description = "APIs សម្រាប់គ្រប់គ្រងកម្រិតសិក្សា និងថ្នាក់រៀនក្រោមចំណុះ")
public class EduLevelController {

    private final EduLevelService eduLevelService;

    public EduLevelController(EduLevelService eduLevelService) {
        this.eduLevelService = eduLevelService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីកម្រិតសិក្សា", description = "ទាញយកបញ្ជីកម្រិតសិក្សាជាមួយ Pagination")
    public ResponseEntity<ApiResponse<PageResponse<EduLevelDto>>> searchLevels(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "sortOrder") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        PageResponse<EduLevelDto> response = eduLevelService.searchLevels(keyword, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកម្រិតសិក្សាជោគជ័យ", response));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីកម្រិតសិក្សាទាំងអស់", description = "ទាញយកបញ្ជីកម្រិតសិក្សាទាំងអស់តាមលំដាប់ Sort Order សម្រាប់ Dropdown")
    public ResponseEntity<ApiResponse<List<EduLevelDto>>> getAllLevels() {
        List<EduLevelDto> list = eduLevelService.getAllLevels();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកម្រិតសិក្សាជោគជ័យ", list));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកព័ត៌មានកម្រិតសិក្សាតាម ID", description = "ទាញយកព័ត៌មានលម្អិតនៃកម្រិតសិក្សាមួយ រួមទាំងថ្នាក់រៀនទាំងអស់")
    public ResponseEntity<ApiResponse<EduLevelDto>> getLevelById(@PathVariable Long id) {
        EduLevelDto dto = eduLevelService.getLevelById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានកម្រិតសិក្សាជោគជ័យ", dto));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតកម្រិតសិក្សាថ្មី", description = "បង្កើតកម្រិតសិក្សាថ្មីដោយកំណត់ឈ្មោះ និងលេខរៀងលំដាប់លំដោយ")
    public ResponseEntity<ApiResponse<EduLevelDto>> createLevel(
            @Valid @RequestBody CreateEduLevelRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        EduLevelDto created = eduLevelService.createLevel(request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតកម្រិតសិក្សាថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែកម្រិតសិក្សា", description = "កែប្រែឈ្មោះ និងលេខរៀងនៃកម្រិតសិក្សា")
    public ResponseEntity<ApiResponse<EduLevelDto>> updateLevel(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEduLevelRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        EduLevelDto updated = eduLevelService.updateLevel(id, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែកម្រិតសិក្សាជោគជ័យ", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "លុបកម្រិតសិក្សា", description = "លុបកម្រិតសិក្សា (មិនអាចលុបបានឡើយប្រសិនបើមានថ្នាក់រៀនកំពុងប្រើប្រាស់)")
    public ResponseEntity<ApiResponse<Void>> deleteLevel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        eduLevelService.deleteLevel(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបកម្រិតសិក្សាជោគជ័យ", null));
    }

    // =========================================================================
    // ថ្នាក់រៀន (GRADES)
    // =========================================================================

    @GetMapping("/grades/all")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីថ្នាក់រៀនទាំងអស់", description = "ទាញយកបញ្ជីថ្នាក់រៀនទាំងអស់ក្នុងប្រព័ន្ធសម្រាប់ Dropdown ថ្នាក់បន្ទាប់ (Next Grade)")
    public ResponseEntity<ApiResponse<List<GradeDto>>> getAllGrades() {
        List<GradeDto> list = eduLevelService.getAllGrades();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីថ្នាក់រៀនជោគជ័យ", list));
    }

    @GetMapping("/{levelId}/grades")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីថ្នាក់រៀនក្នុងកម្រិត", description = "ទាញយកបញ្ជីថ្នាក់រៀនទាំងអស់នៃកម្រិតសិក្សាមួយ")
    public ResponseEntity<ApiResponse<List<GradeDto>>> getGradesByLevel(@PathVariable Long levelId) {
        List<GradeDto> list = eduLevelService.getGradesByLevel(levelId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីថ្នាក់រៀនជោគជ័យ", list));
    }

    @PostMapping("/{levelId}/grades")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតថ្នាក់រៀនថ្មី", description = "បង្កើតថ្នាក់រៀនថ្មីក្រោមចំណុះកម្រិតសិក្សា និងភ្ជាប់ Next Grade សម្រាប់ Promotion")
    public ResponseEntity<ApiResponse<GradeDto>> createGrade(
            @PathVariable Long levelId,
            @Valid @RequestBody CreateGradeRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        GradeDto created = eduLevelService.createGrade(levelId, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតថ្នាក់រៀនថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{levelId}/grades/{gradeId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែព័ត៌មានថ្នាក់រៀន", description = "កែប្រែព័ត៌មានថ្នាក់រៀន លេខរៀង និងថ្នាក់បន្ទាប់ (Next Grade)")
    public ResponseEntity<ApiResponse<GradeDto>> updateGrade(
            @PathVariable Long levelId,
            @PathVariable Long gradeId,
            @Valid @RequestBody UpdateGradeRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        GradeDto updated = eduLevelService.updateGrade(levelId, gradeId, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែថ្នាក់រៀនជោគជ័យ", updated));
    }

    @DeleteMapping("/{levelId}/grades/{gradeId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "លុបថ្នាក់រៀន", description = "លុបថ្នាក់រៀនចេញពីកម្រិតសិក្សា")
    public ResponseEntity<ApiResponse<Void>> deleteGrade(
            @PathVariable Long levelId,
            @PathVariable Long gradeId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        eduLevelService.deleteGrade(levelId, gradeId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបថ្នាក់រៀនជោគជ័យ", null));
    }
}
