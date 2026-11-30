package com.school.student;

import com.school.common.dto.ApiResponse;
import com.school.student.dto.CreateEnrollmentRequest;
import com.school.student.dto.EnrollmentDto;
import com.school.student.dto.TransferStudentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller សម្រាប់គ្រប់គ្រងការចុះឈ្មោះចូលរៀន និងផ្ទេរថ្នាក់ (Enrollment Controller)
 */
@RestController
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollment Management", description = "គ្រប់គ្រងការចុះឈ្មោះសិស្សចូលរៀន ការផ្ទេរថ្នាក់ និងប្រវត្តិចុះឈ្មោះ")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "ចុះឈ្មោះសិស្សចូលរៀនក្នុងថ្នាក់")
    public ResponseEntity<ApiResponse<EnrollmentDto>> enrollStudent(@Valid @RequestBody CreateEnrollmentRequest request) {
        EnrollmentDto enrolled = enrollmentService.enrollStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បានចុះឈ្មោះសិស្សចូលរៀនជោគជ័យ", enrolled));
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "ផ្ទេរសិស្សទៅថ្នាក់ថ្មី (រក្សាប្រវត្តិចាស់)")
    public ResponseEntity<ApiResponse<EnrollmentDto>> transferStudent(@Valid @RequestBody TransferStudentRequest request) {
        EnrollmentDto transferred = enrollmentService.transferStudent(request);
        return ResponseEntity.ok(ApiResponse.ok("បានផ្ទេរសិស្សទៅថ្នាក់ថ្មីជោគជ័យ", transferred));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "មើលប្រវត្តិចុះឈ្មោះចូលរៀនរបស់សិស្ស")
    public ResponseEntity<ApiResponse<List<EnrollmentDto>>> getStudentEnrollmentHistory(@PathVariable Long studentId) {
        List<EnrollmentDto> history = enrollmentService.getStudentEnrollmentHistory(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិចុះឈ្មោះចូលរៀនជោគជ័យ", history));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "មើលបញ្ជីសិស្សសកម្មក្នុងថ្នាក់")
    public ResponseEntity<ApiResponse<List<EnrollmentDto>>> getClassEnrollments(@PathVariable Long classId) {
        List<EnrollmentDto> enrollments = enrollmentService.getClassEnrollments(classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសិស្សក្នុងថ្នាក់ជោគជ័យ", enrollments));
    }
}
