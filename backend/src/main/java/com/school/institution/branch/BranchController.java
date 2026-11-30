package com.school.institution.branch;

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

/**
 * Controller សម្រាប់គ្រប់គ្រងសាខាសាលារៀន (Branch Controller)
 */
@RestController
@RequestMapping("/api/branches")
@Tag(name = "សាខាសាលារៀន (Branches)", description = "APIs សម្រាប់គ្រប់គ្រងសាខាសាលារៀន បង្កើត កែប្រែ បើក/បិទដំណើរការ និងលុប")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីសាខា", description = "ទាញយកបញ្ជីសាខាជាមួយការស្វែងរកតាមឈ្មោះ/កូដ និងការបែងចែកទំព័រ (Pagination)")
    public ResponseEntity<ApiResponse<PageResponse<BranchDto>>> searchBranches(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        PageResponse<BranchDto> response = branchService.searchBranches(keyword, isActive, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសាខាជោគជ័យ", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ទាញយកព័ត៌មានសាខាតាម ID", description = "ទាញយកព័ត៌មានលម្អិតនៃសាខាមួយ")
    public ResponseEntity<ApiResponse<BranchDto>> getBranchById(@PathVariable Long id) {
        BranchDto dto = branchService.getBranchById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានសាខាជោគជ័យ", dto));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "បង្កើតសាខាថ្មី", description = "បង្កើតសាខាថ្មីដោយកំណត់ឈ្មោះ កូដ អាសយដ្ឋាន និងព័ត៌មានទំនាក់ទំនង")
    public ResponseEntity<ApiResponse<BranchDto>> createBranch(
            @Valid @RequestBody CreateBranchRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        BranchDto created = branchService.createBranch(request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតសាខាថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "កែប្រែព័ត៌មានសាខា", description = "កែប្រែព័ត៌មានសាខាដែលមានស្រាប់")
    public ResponseEntity<ApiResponse<BranchDto>> updateBranch(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBranchRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        BranchDto updated = branchService.updateBranch(id, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែព័ត៌មានសាខាជោគជ័យ", updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "បើក ឬបិទដំណើរការសាខា", description = "ផ្លាស់ប្តូរស្ថានភាពសាខា (1: បើកដំណើរការ, 0: បិទដំណើរការ)")
    public ResponseEntity<ApiResponse<BranchDto>> updateBranchStatus(
            @PathVariable Long id,
            @RequestParam Integer active,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        BranchDto updated = branchService.updateBranchStatus(id, active, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("ផ្លាស់ប្តូរស្ថានភាពសាខាជោគជ័យ", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "លុបសាខា (Soft Delete)", description = "លុបសាខាចេញពីប្រព័ន្ធ (មិនអាចលុបបានឡើយប្រសិនបើមានទិន្នន័យកំពុងប្រើប្រាស់)")
    public ResponseEntity<ApiResponse<Void>> deleteBranch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        branchService.deleteBranch(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបសាខាជោគជ័យ", null));
    }
}
