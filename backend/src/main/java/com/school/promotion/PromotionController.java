package com.school.promotion;

import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@Tag(name = "ការឡើងថ្នាក់សិស្ស (Student Promotion Wizard)", description = "APIs សម្រាប់គ្រប់គ្រងដំណើរការឡើងថ្នាក់សិស្សានុសិស្សប្រចាំឆ្នាំ (Promotion Batch & Wizard)")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping("/batches")
    @Operation(summary = "ទាញយកបញ្ជីបាច់ឡើងថ្នាក់ទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<PromotionBatchDto>>> getAllBatches(
            @RequestParam(required = false) Long branchId
    ) {
        List<PromotionBatchDto> list = promotionService.getAllBatches(branchId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីដំណើរការឡើងថ្នាក់ជោគជ័យ", list));
    }

    @GetMapping("/batches/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតបាច់ឡើងថ្នាក់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PromotionBatchDto>> getBatchById(@PathVariable Long id) {
        PromotionBatchDto dto = promotionService.getBatchById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានឡើងថ្នាក់ជោគជ័យ", dto));
    }

    @GetMapping({"/batches/{id}/preview", "/batches/{id}/classes"})
    @Operation(summary = "ទាញយកតារាង Preview តាមថ្នាក់សម្រាប់ Promotion Wizard")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<ClassPromotionGroupDto>>> getBatchPreview(@PathVariable Long id) {
        List<ClassPromotionGroupDto> preview = promotionService.getBatchPreviewGroupedByClass(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកទិន្នន័យ Preview ឡើងថ្នាក់ជោគជ័យ", preview));
    }

    @PostMapping("/batches")
    @Operation(summary = "ចាប់ផ្តើម ឬទាញយកបាច់ឡើងថ្នាក់ DRAFT សម្រាប់ឆ្នាំថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PromotionBatchDto>> createOrGetDraftBatch(
            @Valid @RequestBody CreatePromotionBatchRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        PromotionBatchDto dto = promotionService.createOrGetDraftBatch(request, username);
        return ResponseEntity.ok(ApiResponse.ok("រៀបចំទិន្នន័យឡើងថ្នាក់ស្វ័យប្រវត្តិក្នង DRAFT ជោគជ័យ", dto));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "កែសម្រួលសេចក្តីសម្រេចឡើងថ្នាក់សម្រាប់សិស្សម្នាក់ៗ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PromotionItemDto>> updatePromotionItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdatePromotionItemRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        PromotionItemDto dto = promotionService.updatePromotionItem(itemId, request, username);
        return ResponseEntity.ok(ApiResponse.ok("កែសម្រួលសេចក្តីសម្រេចឡើងថ្នាក់ជោគជ័យ", dto));
    }

    @PostMapping("/batches/{id}/approve")
    @Operation(summary = "អនុម័តបាច់ឡើងថ្នាក់ (បង្កើត ENROLLMENT ថ្មីក្នុងឆ្នាំថ្មី)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PromotionBatchDto>> approveBatch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SCHOOL_DIRECTOR";
        PromotionBatchDto approved = promotionService.approveBatch(id, username);
        return ResponseEntity.ok(ApiResponse.ok("អនុម័តដំណើរការឡើងថ្នាក់ជោគជ័យ! សិស្សទទួលបានការចុះឈ្មោះថ្មីក្នុងឆ្នាំសិក្សាថ្មី។", approved));
    }

    @PostMapping("/batches/{id}/cancel")
    @Operation(summary = "បោះបង់បាច់ឡើងថ្នាក់ DRAFT")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PromotionBatchDto>> cancelBatch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        PromotionBatchDto cancelled = promotionService.cancelBatch(id, username);
        return ResponseEntity.ok(ApiResponse.ok("បានបោះបង់បាច់ឡើងថ្នាក់ដោយជោគជ័យ", cancelled));
    }
}
