package com.school.staff;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Controller សម្រាប់គ្រប់គ្រងបុគ្គលិក និងគ្រូបង្រៀន (Staff Controller)
 */
@RestController
@RequestMapping("/api/staff")
@Tag(name = "បុគ្គលិក & គ្រូបង្រៀន (Staff & Teachers)", description = "APIs សម្រាប់គ្រប់គ្រងព័ត៌មានបុគ្គលិក ប្រវត្តិរូប កិច្ចសន្យា គណនីចូលប្រព័ន្ធ និង Excel Import/Export")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីបុគ្គលិក", description = "ទាញយកបញ្ជីបុគ្គលិកជាមួយ Filter តាមមុខតំណែង សាខា ផ្នែក ស្ថានភាព និង Pagination")
    public ResponseEntity<ApiResponse<PageResponse<StaffDto>>> searchStaff(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PageResponse<StaffDto> response = staffService.searchStaff(
                keyword, position, department, branchId, status, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីបុគ្គលិកជោគជ័យ", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកប្រវត្តិរូបលម្អិតរបស់បុគ្គលិក", description = "ទាញយកព័ត៌មានពេញលេញ រួមទាំងកិច្ចសន្យា ការអប់រំ បទពិសោធន៍ ឯកសារភ្ជាប់ និងគណនី")
    public ResponseEntity<ApiResponse<StaffDetailDto>> getStaffDetail(@PathVariable Long id) {
        StaffDetailDto detail = staffService.getStaffDetail(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិរូបបុគ្គលិកជោគជ័យ", detail));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បង្កើតបុគ្គលិកថ្មី", description = "បង្កើតទិន្នន័យបុគ្គលិក ឬគ្រូបង្រៀនថ្មី (កូដបុគ្គលិកអាច Generate Auto)")
    public ResponseEntity<ApiResponse<StaffDto>> createStaff(
            @Valid @RequestBody CreateStaffRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffDto created = staffService.createStaff(request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតបុគ្គលិកថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "កែប្រែព័ត៌មានបុគ្គលិក", description = "កែប្រែព័ត៌មានផ្ទាល់ខ្លួន មុខតំណែង និងស្ថានភាពការងារ")
    public ResponseEntity<ApiResponse<StaffDto>> updateStaff(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStaffRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffDto updated = staffService.updateStaff(id, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែព័ត៌មានបុគ្គលិកជោគជ័យ", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "លុបបុគ្គលិក (Soft Delete)", description = "លុបបុគ្គលិកចេញពីប្រព័ន្ធ និងបិទគណនីចូលប្រព័ន្ធប្រសិនបើមាន")
    public ResponseEntity<ApiResponse<Void>> deleteStaff(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        staffService.deleteStaff(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបបុគ្គលិកជោគជ័យ", null));
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "ផ្ទុកឡើងរូបថតបុគ្គលិក (Photo Upload)", description = "Upload រូបថតបុគ្គលិកប្រភេទ JPG, PNG, WEBP")
    public ResponseEntity<ApiResponse<StaffDto>> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffDto updated = staffService.uploadPhoto(id, file, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ផ្ទុកឡើងរូបថតបុគ្គលិកជោគជ័យ", updated));
    }

    @PostMapping("/{id}/create-account")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បង្កើតគណនីចូលប្រព័ន្ធជូនបុគ្គលិក", description = "បង្កើតគណនី SYS_USER ភ្ជាប់ជាមួយតួនាទី (ឧ. TEACHER) ជូនបុគ្គលិក")
    public ResponseEntity<ApiResponse<StaffDto>> createLoginAccount(
            @PathVariable Long id,
            @Valid @RequestBody CreateStaffAccountRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffDto updated = staffService.createLoginAccount(id, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតគណនីចូលប្រព័ន្ធជូនបុគ្គលិកជោគជ័យ", updated));
    }

    // =========================================================================
    // កិច្ចសន្យា ការអប់រំ បទពិសោធន៍ ឯកសារ
    // =========================================================================

    @PostMapping("/{id}/contracts")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បន្ថែមកិច្ចសន្យាការងារ", description = "បន្ថែមកិច្ចសន្យាការងារ ប្រាក់បៀវត្សរ៍ និងកាលបរិច្ឆេទជូនបុគ្គលិក")
    public ResponseEntity<ApiResponse<StaffContractDto>> addContract(
            @PathVariable Long id,
            @Valid @RequestBody CreateStaffContractRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffContractDto contract = staffService.addContract(id, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បន្ថែមកិច្ចសន្យាការងារជោគជ័យ", contract));
    }

    @PostMapping("/{id}/educations")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បន្ថែមកម្រិតវប្បធម៌", description = "បន្ថែមកម្រិតសញ្ញាបត្រ គ្រឹះស្ថាន និងជំនាញ")
    public ResponseEntity<ApiResponse<StaffEducationDto>> addEducation(
            @PathVariable Long id,
            @Valid @RequestBody CreateStaffEducationRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffEducationDto edu = staffService.addEducation(id, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បន្ថែមកម្រិតវប្បធម៌ជោគជ័យ", edu));
    }

    @DeleteMapping("/{id}/educations/{educationId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "លុបកម្រិតវប្បធម៌", description = "លុបកំណត់ត្រាកម្រិតវប្បធម៌")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(
            @PathVariable Long id,
            @PathVariable Long educationId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        staffService.deleteEducation(id, educationId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបកម្រិតវប្បធម៌ជោគជ័យ", null));
    }

    @PostMapping("/{id}/experiences")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "បន្ថែមបទពិសោធន៍ការងារ", description = "បន្ថែមប្រវត្តិការងារកន្លងមក")
    public ResponseEntity<ApiResponse<StaffExperienceDto>> addExperience(
            @PathVariable Long id,
            @Valid @RequestBody CreateStaffExperienceRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffExperienceDto exp = staffService.addExperience(id, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បន្ថែមបទពិសោធន៍ការងារជោគជ័យ", exp));
    }

    @DeleteMapping("/{id}/experiences/{experienceId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "លុបបទពិសោធន៍ការងារ", description = "លុបកំណត់ត្រាប្រវត្តិការងារ")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @PathVariable Long id,
            @PathVariable Long experienceId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        staffService.deleteExperience(id, experienceId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបបទពិសោធន៍ការងារជោគជ័យ", null));
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "ផ្ទុកឡើងឯកសារភ្ជាប់", description = "Upload ឯកសារ ឬលិខិតយោងភ្ជាប់ជាមួយប្រវត្តិរូប")
    public ResponseEntity<ApiResponse<StaffDocumentDto>> uploadDocument(
            @PathVariable Long id,
            @RequestParam(value = "documentName", required = false) String documentName,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StaffDocumentDto doc = staffService.uploadDocument(id, documentName, file, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("ផ្ទុកឡើងឯកសារភ្ជាប់ជោគជ័យ", doc));
    }

    @DeleteMapping("/{id}/documents/{documentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "លុបឯកសារភ្ជាប់", description = "លុបឯកសារភ្ជាប់ចេញពីប្រវត្តិរូប")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable Long id,
            @PathVariable Long documentId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        staffService.deleteDocument(id, documentId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបឯកសារភ្ជាប់ជោគជ័យ", null));
    }

    // =========================================================================
    // EXCEL EXPORT & IMPORT
    // =========================================================================

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER', 'ACADEMIC_ADMIN')")
    @Operation(summary = "Export បញ្ជីបុគ្គលិកជា Excel", description = "ទាញយកបញ្ជីបុគ្គលិកជាឯកសារ Excel (.xlsx)")
    public ResponseEntity<byte[]> exportStaffToExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String status
    ) {
        byte[] excelData = staffService.exportStaffToExcel(keyword, position, department, branchId, status);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "staff_list.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "Import បុគ្គលិកពី Excel", description = "ផ្ទុកឡើងឯកសារ Excel (.xlsx) ដើម្បីបញ្ចូលបុគ្គលិកក្នុងបរិមាណច្រើន")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importStaffFromExcel(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        Map<String, Object> result = staffService.importStaffFromExcel(file, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ការនាំចូលទិន្នន័យបុគ្គលិកបានបញ្ចប់", result));
    }

    @GetMapping("/import-template")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'HR_OFFICER')")
    @Operation(summary = "ទាញយកគំរូ Excel សម្រាប់ Import", description = "ទាញយកឯកសារគំរូ (.xlsx) សម្រាប់រៀបចំទិន្នន័យមុនពេល Import")
    public ResponseEntity<byte[]> getImportTemplate() {
        byte[] templateData = staffService.generateImportTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "staff_import_template.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(templateData);
    }
}
