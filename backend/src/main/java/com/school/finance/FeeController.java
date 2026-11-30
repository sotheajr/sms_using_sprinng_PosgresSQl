package com.school.finance;

import com.school.common.dto.ApiResponse;
import com.school.finance.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance/fees")
@Tag(name = "Finance - Fees & Discounts", description = "គ្រប់គ្រងតម្លៃសិក្សា សេវាកម្ម ច្បាប់បញ្ចុះតម្លៃ និងអត្រាប្តូរប្រាក់")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    // ==========================================
    // អត្រាប្តូរប្រាក់ (Exchange Rate)
    // ==========================================

    @GetMapping("/rate")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកអត្រាប្តូរប្រាក់បច្ចុប្បន្ន")
    public ResponseEntity<ApiResponse<ExchangeRateDto>> getCurrentRate() {
        ExchangeRateDto rate = feeService.getCurrentExchangeRate();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកអត្រាប្តូរប្រាក់ជោគជ័យ", rate));
    }

    @PutMapping("/rate")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "កែប្រែអត្រាប្តូរប្រាក់ (USD ទៅ KHR)")
    public ResponseEntity<ApiResponse<ExchangeRateDto>> updateRate(@RequestBody Map<String, BigDecimal> body) {
        BigDecimal rate = body.get("usdToKhr");
        ExchangeRateDto updated = feeService.updateExchangeRate(rate);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែអត្រាប្តូរប្រាក់ជោគជ័យ", updated));
    }

    // ==========================================
    // ប្រភេទថ្លៃសិក្សា & សេវាកម្ម (Fee Items)
    // ==========================================

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីថ្លៃសិក្សា និងសេវាកម្មទាំងអស់")
    public ResponseEntity<ApiResponse<List<FeeItemDto>>> getFeeItems(
            @RequestParam(required = false) Boolean activeOnly
    ) {
        List<FeeItemDto> list = feeService.getAllFeeItems(activeOnly);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីថ្លៃសិក្សាជោគជ័យ", list));
    }

    @GetMapping("/items/grade/{gradeId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីថ្លៃសិក្សាសម្រាប់កម្រិតថ្នាក់ជាក់លាក់")
    public ResponseEntity<ApiResponse<List<FeeItemDto>>> getFeesForGrade(@PathVariable Long gradeId) {
        List<FeeItemDto> list = feeService.getApplicableFeesForGrade(gradeId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកថ្លៃសិក្សាតាមកម្រិតថ្នាក់ជោគជ័យ", list));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "បង្កើតប្រភេទថ្លៃសិក្សាថ្មី")
    public ResponseEntity<ApiResponse<FeeItemDto>> createFeeItem(@Valid @RequestBody CreateFeeItemRequest req) {
        FeeItemDto created = feeService.createFeeItem(req);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតប្រភេទថ្លៃសិក្សាថ្មីជោគជ័យ", created));
    }

    @PutMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "កែប្រែប្រភេទថ្លៃសិក្សា")
    public ResponseEntity<ApiResponse<FeeItemDto>> updateFeeItem(
            @PathVariable Long id,
            @Valid @RequestBody CreateFeeItemRequest req
    ) {
        FeeItemDto updated = feeService.updateFeeItem(id, req);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែប្រភេទថ្លៃសិក្សាជោគជ័យ", updated));
    }

    @DeleteMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "លុបប្រភេទថ្លៃសិក្សា (Soft Delete)")
    public ResponseEntity<ApiResponse<Void>> deleteFeeItem(@PathVariable Long id) {
        feeService.deleteFeeItem(id);
        return ResponseEntity.ok(ApiResponse.ok("លុបប្រភេទថ្លៃសិក្សាជោគជ័យ", null));
    }

    // ==========================================
    // ច្បាប់បញ្ចុះតម្លៃ (Discount Rules)
    // ==========================================

    @GetMapping("/discounts")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីច្បាប់បញ្ចុះតម្លៃទាំងអស់")
    public ResponseEntity<ApiResponse<List<DiscountRuleDto>>> getDiscountRules(
            @RequestParam(required = false) Boolean activeOnly
    ) {
        List<DiscountRuleDto> list = feeService.getAllDiscountRules(activeOnly);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីច្បាប់បញ្ចុះតម្លៃជោគជ័យ", list));
    }

    @PostMapping("/discounts")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "បង្កើតច្បាប់បញ្ចុះតម្លៃថ្មី")
    public ResponseEntity<ApiResponse<DiscountRuleDto>> createDiscountRule(@Valid @RequestBody CreateDiscountRuleRequest req) {
        DiscountRuleDto created = feeService.createDiscountRule(req);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតច្បាប់បញ្ចុះតម្លៃថ្មីជោគជ័យ", created));
    }

    @PutMapping("/discounts/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "កែប្រែច្បាប់បញ្ចុះតម្លៃ")
    public ResponseEntity<ApiResponse<DiscountRuleDto>> updateDiscountRule(
            @PathVariable Long id,
            @Valid @RequestBody CreateDiscountRuleRequest req
    ) {
        DiscountRuleDto updated = feeService.updateDiscountRule(id, req);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែច្បាប់បញ្ចុះតម្លៃជោគជ័យ", updated));
    }

    @DeleteMapping("/discounts/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "លុបច្បាប់បញ្ចុះតម្លៃ (Soft Delete)")
    public ResponseEntity<ApiResponse<Void>> deleteDiscountRule(@PathVariable Long id) {
        feeService.deleteDiscountRule(id);
        return ResponseEntity.ok(ApiResponse.ok("លុបច្បាប់បញ្ចុះតម្លៃជោគជ័យ", null));
    }
}
