package com.school.tracking;

import com.school.common.dto.ApiResponse;
import com.school.tracking.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ឧបករណ៍បញ្ជា API សម្រាប់ប័ណ្ណសរសើរ និងវិញ្ញាបនបត្រ (Certificate Controller)
 */
@RestController
@RequestMapping("/api/certificates")
@Tag(name = "Certificates", description = "រៀបចំប័ណ្ណសរសើរ Designer, Live Preview, និងការចេញប័ណ្ណជាក្រុម (Batch Issue)")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកគំរូប័ណ្ណសរសើរទាំងអស់")
    public ResponseEntity<ApiResponse<List<CertificateTemplateDto>>> getAllTemplates() {
        List<CertificateTemplateDto> templates = certificateService.getAllTemplates();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកគំរូប័ណ្ណសរសើរជោគជ័យ", templates));
    }

    @GetMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកគំរូប័ណ្ណសរសើរតាម ID")
    public ResponseEntity<ApiResponse<CertificateTemplateDto>> getTemplateById(@PathVariable Long id) {
        CertificateTemplateDto dto = certificateService.getTemplateById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកគំរូប័ណ្ណសរសើរជោគជ័យ", dto));
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតគំរូប័ណ្ណសរសើរថ្មី")
    public ResponseEntity<ApiResponse<CertificateTemplateDto>> createTemplate(
            @Valid @RequestBody CreateCertificateTemplateRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        CertificateTemplateDto created = certificateService.createTemplate(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតគំរូប័ណ្ណសរសើរជោគជ័យ", created));
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែគំរូប័ណ្ណសរសើរ")
    public ResponseEntity<ApiResponse<CertificateTemplateDto>> updateTemplate(
            @PathVariable Long id,
            @Valid @RequestBody CreateCertificateTemplateRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        CertificateTemplateDto updated = certificateService.updateTemplate(id, request, username);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែគំរូប័ណ្ណសរសើរជោគជ័យ", updated));
    }

    @PostMapping("/batch-issue")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ចេញប័ណ្ណសរសើរជាក្រុមដល់សិស្សក្នុងតារាងកិត្តិយស (Batch Issue Certificates)")
    public ResponseEntity<ApiResponse<List<CertificateIssueDto>>> batchIssueCertificates(
            @Valid @RequestBody BatchIssueCertificateRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        List<CertificateIssueDto> issuedList = certificateService.batchIssueCertificates(request, username);
        return ResponseEntity.ok(ApiResponse.ok("ចេញប័ណ្ណសរសើរជាក្រុមចំនួន " + issuedList.size() + " ច្បាប់ជោគជ័យ", issuedList));
    }

    @PostMapping("/preview")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "មើលគំរូប័ណ្ណសរសើរផ្ទាល់ (Live Preview)")
    public ResponseEntity<ApiResponse<CertificateIssueDto>> previewCertificate(
            @RequestBody CertificatePreviewRequest request
    ) {
        CertificateIssueDto preview = certificateService.previewCertificate(request);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកការមើលគំរូជោគជ័យ", preview));
    }

    @GetMapping("/issued")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីប័ណ្ណសរសើរដែលបានចេញ")
    public ResponseEntity<ApiResponse<List<CertificateIssueDto>>> getIssuedCertificates(
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Long templateId
    ) {
        List<CertificateIssueDto> list = certificateService.getIssuedCertificates(examId, templateId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីប័ណ្ណសរសើរដែលបានចេញជោគជ័យ", list));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកប័ណ្ណសរសើររបស់សិស្ស")
    public ResponseEntity<ApiResponse<List<CertificateIssueDto>>> getStudentCertificates(
            @PathVariable Long studentId
    ) {
        List<CertificateIssueDto> list = certificateService.getStudentCertificates(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប័ណ្ណសរសើររបស់សិស្សជោគជ័យ", list));
    }
}
