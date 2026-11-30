package com.school.student;

import com.school.common.dto.ApiResponse;
import com.school.student.dto.IdCardIssueDto;
import com.school.student.dto.IdCardTemplateDto;
import com.school.student.dto.StudentCardBatchDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller សម្រាប់គ្រប់គ្រង និងបោះពុម្ពកាតសិស្ស (ID Card Controller)
 */
@RestController
@RequestMapping("/api/id-cards")
@Tag(name = "ID Card Management", description = "គ្រប់គ្រងគំរូកាតសិស្ស និងការបោះពុម្ពកាតសិស្សជាបាច់តាមថ្នាក់រៀន")
public class IdCardController {

    private final IdCardService idCardService;

    public IdCardController(IdCardService idCardService) {
        this.idCardService = idCardService;
    }

    @GetMapping("/template")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "យកគំរូកាតសិស្សលំនាំដើម")
    public ResponseEntity<ApiResponse<IdCardTemplateDto>> getDefaultTemplate() {
        IdCardTemplateDto template = idCardService.getDefaultTemplate();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកគំរូកាតសិស្សជោគជ័យ", template));
    }

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "យកបញ្ជីគំរូកាតទាំងអស់")
    public ResponseEntity<ApiResponse<List<IdCardTemplateDto>>> getAllTemplates() {
        List<IdCardTemplateDto> list = idCardService.getAllTemplates();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីគំរូកាតជោគជ័យ", list));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "រៀបចំទិន្នន័យកាតសិស្សជាបាច់តាមថ្នាក់រៀនសម្រាប់បោះពុម្ព (Batch Print per Class)")
    public ResponseEntity<ApiResponse<StudentCardBatchDto>> getCardBatchForClass(@PathVariable Long classId) {
        StudentCardBatchDto batch = idCardService.getCardBatchForClass(classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យកាតសិស្សតាមថ្នាក់ជោគជ័យ", batch));
    }

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "ចេញកាតសិស្សថ្មី")
    public ResponseEntity<ApiResponse<IdCardIssueDto>> issueCard(
            @RequestParam Long studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam(required = false) Long templateId
    ) {
        IdCardIssueDto issued = idCardService.issueCard(studentId, expiryDate, templateId);
        return ResponseEntity.ok(ApiResponse.ok("បានចេញកាតសិស្សជោគជ័យ", issued));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ស្វែងរកកាតសកម្មរបស់សិស្ស")
    public ResponseEntity<ApiResponse<IdCardIssueDto>> getActiveCardForStudent(@PathVariable Long studentId) {
        IdCardIssueDto card = idCardService.getActiveCardForStudent(studentId).orElse(null);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកាតសិស្សជោគជ័យ", card));
    }
}
