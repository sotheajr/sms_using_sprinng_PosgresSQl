package com.school.auth;

import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Controller សម្រាប់គ្រប់គ្រងការផ្ទៀងផ្ទាត់ និងចូលប្រព័ន្ធ (Auth Controller)
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "ការផ្ទៀងផ្ទាត់ (Authentication)", description = "APIs សម្រាប់ Login, Refresh Token, Logout និងទាញយកព័ត៌មានគណនីបច្ចុប្បន្ន")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "ចូលប្រើប្រាស់ប្រព័ន្ធ (Login)", description = "ផ្ទៀងផ្ទាត់ឈ្មោះអ្នកប្រើប្រាស់ និងពាក្យសម្ងាត់ រួចផ្តល់ Access & Refresh Token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request,
                                                           HttpServletRequest httpRequest) {
        AuthResponse response = authService.login(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.ok("ចូលប្រព័ន្ធបានជោគជ័យ", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "បន្តសុពលភាព Token (Refresh Token)", description = "ផ្តល់ Access Token ថ្មីដោយប្រើប្រាស់ Refresh Token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.ok("បន្តសុពលភាព Token ជោគជ័យ", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "ចាកចេញពីប្រព័ន្ធ (Logout)", description = "កត់ត្រាការចាកចេញពីប្រព័ន្ធ")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal UserDetails userDetails,
                                                    HttpServletRequest httpRequest) {
        String username = userDetails != null ? userDetails.getUsername() : "ANONYMOUS";
        authService.logout(username, httpRequest);
        return ResponseEntity.ok(ApiResponse.ok("ចាកចេញពីប្រព័ន្ធបានជោគជ័យ", null));
    }

    @GetMapping("/me")
    @Operation(summary = "ព័ត៌មានគណនីបច្ចុប្បន្ន (Current User Profile)", description = "ទាញយកព័ត៌មានអ្នកប្រើប្រាស់ដែលកំពុង Login")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMe(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body(ApiResponse.fail("ពុំមានសិទ្ធិចូលដំណើរការឡើយ"));
        }
        UserProfileResponse profile = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានជោគជ័យ", profile));
    }
}
