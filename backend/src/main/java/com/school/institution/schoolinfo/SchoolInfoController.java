package com.school.institution.schoolinfo;

import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller សម្រាប់គ្រប់គ្រងព័ត៌មានទូទៅនៃសាលារៀន (School Info Controller)
 */
@RestController
@RequestMapping("/api/school-info")
@Tag(name = "ព័ត៌មានសាលារៀន (School Information)", description = "APIs សម្រាប់ទាញយក និងកែប្រែព័ត៌មានទូទៅ រូបសញ្ញា ត្រា និងហត្ថលេខានាយក")
public class SchoolInfoController {

    private final SchoolInfoService schoolInfoService;

    public SchoolInfoController(SchoolInfoService schoolInfoService) {
        this.schoolInfoService = schoolInfoService;
    }

    @GetMapping
    @Operation(summary = "ទាញយកព័ត៌មានសាលារៀន", description = "ទាញយកព័ត៌មានទូទៅនៃសាលារៀន រួមមានឈ្មោះ អាសយដ្ឋាន រូបសញ្ញា និងត្រា")
    public ResponseEntity<ApiResponse<SchoolInfoDto>> getSchoolInfo() {
        SchoolInfoDto dto = schoolInfoService.getSchoolInfo();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានសាលារៀនជោគជ័យ", dto));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែព័ត៌មានសាលារៀន", description = "កែប្រែឈ្មោះសាលា អាសយដ្ឋាន ទូរស័ព្ទ អ៊ីមែល និងឈ្មោះនាយកសាលា")
    public ResponseEntity<ApiResponse<SchoolInfoDto>> updateSchoolInfo(
            @Valid @RequestBody UpdateSchoolInfoRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        SchoolInfoDto updated = schoolInfoService.updateSchoolInfo(request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែព័ត៌មានសាលារៀនជោគជ័យ", updated));
    }

    @PostMapping(value = "/upload-logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ផ្ទុកឡើងរូបសញ្ញាសាលា (Logo)", description = "Upload រូបសញ្ញាសាលារៀន (Logo) ប្រភេទ JPG, PNG, WEBP, SVG")
    public ResponseEntity<ApiResponse<SchoolInfoDto>> uploadLogo(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        SchoolInfoDto updated = schoolInfoService.uploadLogo(file, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ផ្ទុកឡើងរូបសញ្ញាសាលាជោគជ័យ", updated));
    }

    @PostMapping(value = "/upload-stamp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ផ្ទុកឡើងរូបត្រាសាលា (Stamp)", description = "Upload រូបត្រាសាលារៀន (Official Stamp) ប្រភេទ JPG, PNG, WEBP, SVG")
    public ResponseEntity<ApiResponse<SchoolInfoDto>> uploadStamp(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        SchoolInfoDto updated = schoolInfoService.uploadStamp(file, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ផ្ទុកឡើងរូបត្រាសាលាជោគជ័យ", updated));
    }

    @PostMapping(value = "/upload-signature", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ផ្ទុកឡើងហត្ថលេខានាយកសាលា (Signature)", description = "Upload រូបហត្ថលេខានាយកសាលា ប្រភេទ JPG, PNG, WEBP, SVG")
    public ResponseEntity<ApiResponse<SchoolInfoDto>> uploadSignature(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        SchoolInfoDto updated = schoolInfoService.uploadSignature(file, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ផ្ទុកឡើងហត្ថលេខានាយកសាលាជោគជ័យ", updated));
    }
}
