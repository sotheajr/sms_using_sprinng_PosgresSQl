package com.school.letter;

import com.school.common.dto.ApiResponse;
import com.school.letter.dto.*;
import com.school.user.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/letters")
@Tag(name = "ចេញលិខិតរដ្ឋបាលផ្សេងៗ (Administrative Letters)", description = "APIs សម្រាប់គ្រប់គ្រងគំរូលិខិត និងការចេញលិខិតរដ្ឋបាលផ្លូវការ")
public class LetterController {

    private final LetterService letterService;

    public LetterController(LetterService letterService) {
        this.letterService = letterService;
    }

    // -------------------------------------------------------------------------
    // Templates
    // -------------------------------------------------------------------------

    @GetMapping("/templates")
    @Operation(summary = "ទាញយកបញ្ជីគំរូលិខិតទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER')")
    public ResponseEntity<ApiResponse<List<LetterTemplateDto>>> getAllTemplates(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីគំរូលិខិតជោគជ័យ", letterService.getAllTemplates(branchId)));
    }

    @GetMapping("/templates/active")
    @Operation(summary = "ទាញយកបញ្ជីគំរូលិខិតសកម្ម")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<LetterTemplateDto>>> getActiveTemplates(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីគំរូលិខិតសកម្មជោគជ័យ", letterService.getActiveTemplates(branchId)));
    }

    @GetMapping("/templates/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតគំរូលិខិត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER')")
    public ResponseEntity<ApiResponse<LetterTemplateDto>> getTemplateById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានគំរូលិខិតជោគជ័យ", letterService.getTemplateById(id)));
    }

    @PostMapping("/templates")
    @Operation(summary = "បង្កើតគំរូលិខិតថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<LetterTemplateDto>> createTemplate(
            @Valid @RequestBody CreateLetterTemplateRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតគំរូលិខិតជោគជ័យ", letterService.createTemplate(req, branchId, user)));
    }

    // -------------------------------------------------------------------------
    // Issues
    // -------------------------------------------------------------------------

    @GetMapping("/issues")
    @Operation(summary = "ទាញយកបញ្ជីលិខិតដែលបានចេញទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER')")
    public ResponseEntity<ApiResponse<List<LetterIssueDto>>> getAllIssues(
            @RequestParam(required = false) Long branchId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីលិខិតជោគជ័យ", letterService.getAllIssues(branchId)));
    }

    @GetMapping("/issues/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតលិខិត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER', 'TEACHER')")
    public ResponseEntity<ApiResponse<LetterIssueDto>> getIssueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានលិខិតជោគជ័យ", letterService.getIssueById(id)));
    }

    @PostMapping("/issues")
    @Operation(summary = "ចេញលិខិតរដ្ឋបាលថ្មី (Auto-Sequential Letter No & Snapshot Content)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'HR_OFFICER')")
    public ResponseEntity<ApiResponse<LetterIssueDto>> issueLetter(
            @Valid @RequestBody IssueLetterRequest req,
            @RequestParam(required = false) Long branchId,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("ចេញលិខិតរដ្ឋបាលជោគជ័យ", letterService.issueLetter(req, branchId, user)));
    }

    @PutMapping("/issues/{id}/cancel")
    @Operation(summary = "លុបចោលលិខិតរដ្ឋបាល")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<LetterIssueDto>> cancelLetter(
            @PathVariable Long id,
            @Valid @RequestBody CancelLetterRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        return ResponseEntity.ok(ApiResponse.ok("លុបចោលលិខិតរដ្ឋបាលជោគជ័យ", letterService.cancelLetter(id, req, user)));
    }
}
