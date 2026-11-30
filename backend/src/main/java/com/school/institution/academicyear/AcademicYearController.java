package com.school.institution.academicyear;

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
 * Controller សម្រាប់គ្រប់គ្រងឆ្នាំសិក្សា និងឆមាសសិក្សា (Academic Year & Term Controller)
 */
@RestController
@RequestMapping("/api/academic-years")
@Tag(name = "ឆ្នាំសិក្សា & ឆមាស (Academic Years & Terms)", description = "APIs សម្រាប់គ្រប់គ្រងឆ្នាំសិក្សា កំណត់ឆ្នាំបច្ចុប្បន្ន និងគ្រប់គ្រងឆមាសសិក្សា")
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    public AcademicYearController(AcademicYearService academicYearService) {
        this.academicYearService = academicYearService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីឆ្នាំសិក្សា", description = "ទាញយកបញ្ជីឆ្នាំសិក្សាទាំងអស់ជាមួយការស្វែងរក និង Pagination")
    public ResponseEntity<ApiResponse<PageResponse<AcademicYearDto>>> searchAcademicYears(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PageResponse<AcademicYearDto> response = academicYearService.searchAcademicYears(keyword, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីឆ្នាំសិក្សាជោគជ័យ", response));
    }

    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកឆ្នាំសិក្សាបច្ចុប្បន្ន", description = "ទាញយកព័ត៌មានឆ្នាំសិក្សាដែលកំពុងដំណើរការ (is_current = 1)")
    public ResponseEntity<ApiResponse<AcademicYearDto>> getCurrentAcademicYear() {
        AcademicYearDto dto = academicYearService.getCurrentAcademicYear();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកឆ្នាំសិក្សាបច្ចុប្បន្នជោគជ័យ", dto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកព័ត៌មានឆ្នាំសិក្សាតាម ID", description = "ទាញយកព័ត៌មានលម្អិតនៃឆ្នាំសិក្សាមួយ")
    public ResponseEntity<ApiResponse<AcademicYearDto>> getAcademicYearById(@PathVariable Long id) {
        AcademicYearDto dto = academicYearService.getAcademicYearById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានឆ្នាំសិក្សាជោគជ័យ", dto));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតឆ្នាំសិក្សាថ្មី", description = "បង្កើតឆ្នាំសិក្សាថ្មីដោយកំណត់ឈ្មោះ កាលបរិច្ឆេទចាប់ផ្តើម និងបញ្ចប់")
    public ResponseEntity<ApiResponse<AcademicYearDto>> createAcademicYear(
            @Valid @RequestBody CreateAcademicYearRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        AcademicYearDto created = academicYearService.createAcademicYear(request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតឆ្នាំសិក្សាថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែឆ្នាំសិក្សា", description = "កែប្រែព័ត៌មាន និងកាលបរិច្ឆេទនៃឆ្នាំសិក្សា")
    public ResponseEntity<ApiResponse<AcademicYearDto>> updateAcademicYear(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAcademicYearRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        AcademicYearDto updated = academicYearService.updateAcademicYear(id, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែឆ្នាំសិក្សាជោគជ័យ", updated));
    }

    @PatchMapping("/{id}/current")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កំណត់ជាឆ្នាំសិក្សាបច្ចុប្បន្ន", description = "កំណត់ឆ្នាំសិក្សានេះជា Current Academic Year (ឆ្នាំផ្សេងៗនឹងត្រូវដោះលែងមកជាធម្មតា)")
    public ResponseEntity<ApiResponse<AcademicYearDto>> setCurrentAcademicYear(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        AcademicYearDto updated = academicYearService.setCurrentAcademicYear(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កំណត់ជាឆ្នាំសិក្សាបច្ចុប្បន្នជោគជ័យ", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "លុបឆ្នាំសិក្សា", description = "លុបឆ្នាំសិក្សា (មិនអាចលុបឆ្នាំសិក្សាបច្ចុប្បន្នបានឡើយ)")
    public ResponseEntity<ApiResponse<Void>> deleteAcademicYear(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        academicYearService.deleteAcademicYear(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបឆ្នាំសិក្សាជោគជ័យ", null));
    }

    // =========================================================================
    // ឆមាសសិក្សា (TERMS)
    // =========================================================================

    @GetMapping("/{yearId}/terms")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីឆមាសនៃឆ្នាំសិក្សា", description = "ទាញយកបញ្ជីឆមាសទាំងអស់ដែលជាកម្មសិទ្ធិរបស់ឆ្នាំសិក្សាមួយ")
    public ResponseEntity<ApiResponse<List<TermDto>>> getTermsByAcademicYear(@PathVariable Long yearId) {
        List<TermDto> terms = academicYearService.getTermsByAcademicYear(yearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីឆមាសជោគជ័យ", terms));
    }

    @PostMapping("/{yearId}/terms")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតឆមាសថ្មីក្នុងឆ្នាំសិក្សា", description = "បង្កើតឆមាសថ្មី (ធានាកាលបរិច្ឆេទស្ថិតក្នុងឆ្នាំសិក្សា និងមិនជាន់គ្នាជាមួយឆមាសផ្សេង)")
    public ResponseEntity<ApiResponse<TermDto>> createTerm(
            @PathVariable Long yearId,
            @Valid @RequestBody CreateTermRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        TermDto created = academicYearService.createTerm(yearId, request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតឆមាសថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{yearId}/terms/{termId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "កែប្រែព័ត៌មានឆមាស", description = "កែប្រែព័ត៌មាន និងកាលបរិច្ឆេទឆមាស")
    public ResponseEntity<ApiResponse<TermDto>> updateTerm(
            @PathVariable Long yearId,
            @PathVariable Long termId,
            @Valid @RequestBody UpdateTermRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        TermDto updated = academicYearService.updateTerm(yearId, termId, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែឆមាសជោគជ័យ", updated));
    }

    @DeleteMapping("/{yearId}/terms/{termId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "លុបឆមាស", description = "លុបឆមាសសិក្សាចេញពីឆ្នាំសិក្សា")
    public ResponseEntity<ApiResponse<Void>> deleteTerm(
            @PathVariable Long yearId,
            @PathVariable Long termId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        academicYearService.deleteTerm(yearId, termId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបឆមាសជោគជ័យ", null));
    }
}
