package com.school.classroom.schoolclass;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller សម្រាប់គ្រប់គ្រងថ្នាក់រៀន
 */
@RestController
@RequestMapping("/api/classes")
@Tag(name = "គ្រប់គ្រងថ្នាក់រៀន (Class Management)", description = "APIs សម្រាប់ស្វែងរក បង្កើត កែប្រែ ចាត់ចែងមុខវិជ្ជា/គ្រូ និងចម្លងថ្នាក់ពីឆ្នាំមុន")
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    public SchoolClassController(SchoolClassService schoolClassService) {
        this.schoolClassService = schoolClassService;
    }

    @GetMapping
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីថ្នាក់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<PageResponse<SchoolClassDto>>> getClasses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long academicYearId,
            @RequestParam(required = false) Long gradeId,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String shift,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<SchoolClassDto> result = schoolClassService.searchClasses(keyword, academicYearId, gradeId, branchId, shift, pageable);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីថ្នាក់រៀនជោគជ័យ", result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតថ្នាក់រៀន និងមុខវិជ្ជា/គ្រូបង្រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<ClassDetailDto>> getClassById(@PathVariable Long id) {
        ClassDetailDto dto = schoolClassService.getClassById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានលម្អិតថ្នាក់រៀនជោគជ័យ", dto));
    }

    @PostMapping
    @Operation(summary = "បង្កើតថ្នាក់រៀនថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolClassDto>> createClass(@Valid @RequestBody CreateClassRequest request) {
        SchoolClassDto dto = schoolClassService.createClass(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("បានបង្កើតថ្នាក់រៀនថ្មីដោយជោគជ័យ", dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "កែប្រែព័ត៌មានថ្នាក់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolClassDto>> updateClass(
            @PathVariable Long id,
            @Valid @RequestBody UpdateClassRequest request
    ) {
        SchoolClassDto dto = schoolClassService.updateClass(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មានថ្នាក់រៀនដោយជោគជ័យ", dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "លុបថ្នាក់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClass(@PathVariable Long id) {
        schoolClassService.deleteClass(id);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបថ្នាក់រៀនដោយជោគជ័យ", null));
    }

    @PostMapping("/{id}/assign-subjects")
    @Operation(summary = "ចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (Assignment Matrix)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<ClassDetailDto>> assignSubjectTeachers(
            @PathVariable Long id,
            @Valid @RequestBody AssignSubjectTeacherRequest request
    ) {
        ClassDetailDto dto = schoolClassService.assignSubjectTeachers(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនដោយជោគជ័យ", dto));
    }

    @PostMapping("/copy-from-year")
    @Operation(summary = "ចម្លងថ្នាក់រៀនពីឆ្នាំសិក្សាមុន (Copy Classes from Previous Year)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<CopyClassesResultDto>> copyClassesFromPreviousYear(
            @Valid @RequestBody CopyClassesRequest request
    ) {
        CopyClassesResultDto result = schoolClassService.copyClassesFromPreviousYear(request);
        return ResponseEntity.ok(ApiResponse.ok("បានចម្លងថ្នាក់រៀនដោយជោគជ័យ", result));
    }
}
