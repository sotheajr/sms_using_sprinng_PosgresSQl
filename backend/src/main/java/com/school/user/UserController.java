package com.school.user;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management Controller)
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "គ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management)", description = "APIs សម្រាប់បង្កើត កែប្រែ លុប ស្វែងរក និងកំណត់ពាក្យសម្ងាត់អ្នកប្រើប្រាស់")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីអ្នកប្រើប្រាស់", description = "គាំទ្រការស្វែងរក ចម្រាញ់តាមតួនាទី តម្រៀប និងបែងចែកទំព័រ (Pagination)")
    public ResponseEntity<ApiResponse<PageResponse<UserDto>>> getUsers(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String role,
        @RequestParam(required = false) Integer isActive,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortField,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PageResponse<UserDto> response = userService.searchUsers(search, role, isActive, page, size, sortField, sortDir);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីអ្នកប្រើប្រាស់ជោគជ័យ", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតអ្នកប្រើប្រាស់តាម ID")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានជោគជ័យ", user));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "បង្កើតអ្នកប្រើប្រាស់ថ្មី")
    public ResponseEntity<ApiResponse<UserDto>> createUser(
        @Valid @RequestBody CreateUserRequest request,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        UserDto created = userService.createUser(request, performedBy, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតអ្នកប្រើប្រាស់ថ្មីបានជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "កែប្រែព័ត៌មានអ្នកប្រើប្រាស់")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
        @PathVariable Long id,
        @Valid @RequestBody UpdateUserRequest request,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        UserDto updated = userService.updateUser(id, request, performedBy, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែព័ត៌មានជោគជ័យ", updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "បើក ឬបិទដំណើរការគណនី (Activate/Deactivate)")
    public ResponseEntity<ApiResponse<UserDto>> toggleStatus(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        UserDto updated = userService.toggleUserStatus(id, performedBy, clientIp);
        String msg = (updated.getIsActive() == 1) ? "បានបើកដំណើរការគណនីជោគជ័យ" : "បានផ្អាកដំណើរការគណនីជោគជ័យ";
        return ResponseEntity.ok(ApiResponse.ok(msg, updated));
    }

    @PatchMapping("/{id}/unlock")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "ដោះសោរគណនី (Unlock User)")
    public ResponseEntity<ApiResponse<UserDto>> unlockUser(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        UserDto updated = userService.unlockUser(id, performedBy, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("បានដោះសោរគណនីជោគជ័យ", updated));
    }

    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "កំណត់ពាក្យសម្ងាត់ឡើងវិញ (Reset Password)")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
        @PathVariable Long id,
        @Valid @RequestBody ResetPasswordRequest request,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        userService.resetPassword(id, request, performedBy, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("កំណត់ពាក្យសម្ងាត់ថ្មីបានជោគជ័យ", null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DEVELOPER')")
    @Operation(summary = "លុបអ្នកប្រើប្រាស់ (Soft Delete)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails,
        HttpServletRequest httpRequest
    ) {
        String performedBy = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = getClientIp(httpRequest);
        userService.deleteUser(id, performedBy, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("លុបអ្នកប្រើប្រាស់បានជោគជ័យ", null));
    }

    @GetMapping("/{id}/login-history")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
    @Operation(summary = "ទាញយកប្រវត្តិចូលប្រើប្រាស់ប្រព័ន្ធរបស់អ្នកប្រើប្រាស់")
    public ResponseEntity<ApiResponse<PageResponse<UserLoginHistoryDto>>> getLoginHistory(
        @PathVariable Long id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        PageResponse<UserLoginHistoryDto> history = userService.getUserLoginHistory(id, page, size);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិចូលជោគជ័យ", history));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ទាញយកបញ្ជីតួនាទីទាំងអស់ (All Roles)")
    public ResponseEntity<ApiResponse<List<RoleDto>>> getAllRoles() {
        List<RoleDto> roles = userService.getAllRoles();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីតួនាទីជោគជ័យ", roles));
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isEmpty()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
