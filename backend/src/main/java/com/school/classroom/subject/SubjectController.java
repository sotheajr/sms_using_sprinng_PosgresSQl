package com.school.classroom.subject;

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

import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រងមុខវិជ្ជាសិក្សា
 */
@RestController
@RequestMapping("/api/subjects")
@Tag(name = "គ្រប់គ្រងមុខវិជ្ជា (Subject Management)", description = "APIs សម្រាប់ស្វែងរក បង្កើត កែប្រែ និងលុបមុខវិជ្ជា")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីមុខវិជ្ជា", description = "គាំទ្រ Pagination និងការស្វែងរកតាមពាក្យគន្លឹះ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<PageResponse<SubjectDto>>> getSubjects(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<SubjectDto> result = subjectService.searchSubjects(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីមុខវិជ្ជាជោគជ័យ", result));
    }

    @GetMapping("/all")
    @Operation(summary = "ទាញយកមុខវិជ្ជាទាំងអស់", description = "សម្រាប់ប្រើប្រាស់ក្នុង Dropdown ឬការចាត់ចែងម៉ោងបង្រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<SubjectDto>>> getAllSubjects() {
        List<SubjectDto> list = subjectService.getAllSubjects();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកមុខវិជ្ជាទាំងអស់ជោគជ័យ", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានមុខវិជ្ជាតាម ID")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<SubjectDto>> getSubjectById(@PathVariable Long id) {
        SubjectDto dto = subjectService.getSubjectById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានមុខវិជ្ជាជោគជ័យ", dto));
    }

    @PostMapping
    @Operation(summary = "បង្កើតមុខវិជ្ជាថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SubjectDto>> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        SubjectDto dto = subjectService.createSubject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("បានបង្កើតមុខវិជ្ជាថ្មីដោយជោគជ័យ", dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "កែប្រែព័ត៌មានមុខវិជ្ជា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SubjectDto>> updateSubject(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSubjectRequest request
    ) {
        SubjectDto dto = subjectService.updateSubject(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មានមុខវិជ្ជាដោយជោគជ័យ", dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "លុបមុខវិជ្ជា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបមុខវិជ្ជាដោយជោគជ័យ", null));
    }
}
