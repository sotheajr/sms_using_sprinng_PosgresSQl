package com.school.developer;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/developer")
@Tag(name = "ផ្ទាំងអ្នកអភិវឌ្ឍន៍ (Developer Panel)", description = "APIs សម្រាប់អ្នកអភិវឌ្ឍន៍ប្រព័ន្ធ (Audit Logs, System Health, Errors, Settings, Support Card)")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "ស្វែងរកកំណត់ត្រាសវនកម្ម (Audit Logs Search)")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto>>> searchAuditLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<AuditLogDto> response = developerService.searchAuditLogs(
                username, actionType, entityName, startDate, endDate, page, size
        );
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកំណត់ត្រាសវនកម្មជោគជ័យ", response));
    }

    @GetMapping("/health")
    @Operation(summary = "ពិនិត្យសុខភាពប្រព័ន្ធ និងស្ថានភាព Database")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<SystemHealthDto>> getSystemHealth() {
        SystemHealthDto health = developerService.getSystemHealth();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានសុខភាពប្រព័ន្ធជោគជ័យ", health));
    }

    @GetMapping("/errors")
    @Operation(summary = "ទាញយកកំហុសថ្មីៗក្នុងប្រព័ន្ធ (Recent System Errors)")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<List<SystemErrorLogDto>>> getRecentErrors() {
        List<SystemErrorLogDto> errors = developerService.getRecentErrors();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីកំហុសថ្មីៗជោគជ័យ", errors));
    }

    @GetMapping("/support-card")
    @Operation(summary = "ទាញយកព័ត៌មាន Support Card សម្រាប់បង្ហាញលើ Sidebar Footer")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SupportCardDto>> getSupportCard() {
        SupportCardDto dto = developerService.getSupportCard();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មាន Support Card ជោគជ័យ", dto));
    }

    @PutMapping("/support-card")
    @Operation(summary = "កែសម្រួល Support Card (Developer Only)")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<SupportCardDto>> updateSupportCard(
            @Valid @RequestBody UpdateSupportCardRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        SupportCardDto updated = developerService.updateSupportCard(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មាន Support Card ជោគជ័យ", updated));
    }

    @GetMapping("/settings")
    @Operation(summary = "ទាញយកការកំណត់ប្រព័ន្ធ (System Settings)")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<SystemSettingsDto>> getSystemSettings() {
        SystemSettingsDto settings = developerService.getSystemSettings();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកការកំណត់ប្រព័ន្ធជោគជ័យ", settings));
    }

    @PutMapping("/settings")
    @Operation(summary = "កែសម្រួលការកំណត់ប្រព័ន្ធ (Developer Only)")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<ApiResponse<SystemSettingsDto>> updateSystemSettings(
            @Valid @RequestBody UpdateSystemSettingsRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        SystemSettingsDto updated = developerService.updateSystemSettings(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែការកំណត់ប្រព័ន្ធជោគជ័យ", updated));
    }
}
