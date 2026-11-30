package com.school.finance;

import com.school.common.dto.ApiResponse;
import com.school.finance.dto.*;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance/payments")
@Tag(name = "Finance - Payments & Cashier", description = "ទូទាត់ប្រាក់ (ពេញ/ផ្នែក), ចេញបង្កាន់ដៃទទួលប្រាក់, និងរបាយការណ៍បង់ប្រាក់សិស្ស")
public class PaymentController {

    private final PaymentService paymentService;
    private final SysUserRepository sysUserRepository;

    public PaymentController(PaymentService paymentService, SysUserRepository sysUserRepository) {
        this.paymentService = paymentService;
        this.sysUserRepository = sysUserRepository;
    }

    private SysUser getCurrentUser(Authentication authentication) {
        if (authentication == null) return null;
        return sysUserRepository.findByUsernameAndIsDeleted(authentication.getName(), 0).orElse(null);
    }

    @GetMapping("/cashier/search")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ស្វែងរកសិស្សសម្រាប់ Cashier (តាមអត្តលេខ ឬឈ្មោះ)")
    public ResponseEntity<ApiResponse<CashierStudentDto>> getCashierStudent(@RequestParam String query) {
        CashierStudentDto student = paymentService.getCashierStudent(query);
        return ResponseEntity.ok(ApiResponse.ok("ស្វែងរកព័ត៌មានសិស្សជោគជ័យ", student));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទទួលការទូទាត់ប្រាក់ (ពេញលេញ ឬផ្នែក) និងបង្កើតបង្កាន់ដៃទទួលប្រាក់")
    public ResponseEntity<ApiResponse<ReceiptDto>> processPayment(
            @Valid @RequestBody CreatePaymentRequest req,
            Authentication authentication
    ) {
        SysUser user = getCurrentUser(authentication);
        ReceiptDto receipt = paymentService.processPayment(req, user);
        return ResponseEntity.ok(ApiResponse.ok("ទូទាត់ប្រាក់បានជោគជ័យ", receipt));
    }

    @GetMapping("/receipts/{receiptNo}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបង្កាន់ដៃទទួលប្រាក់ជាអក្សរខ្មែរតាមលេខបង្កាន់ដៃ")
    public ResponseEntity<ApiResponse<ReceiptDto>> getReceipt(@PathVariable String receiptNo) {
        ReceiptDto receipt = paymentService.getReceiptByReceiptNo(receiptNo);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបង្កាន់ដៃជោគជ័យ", receipt));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីប្រវត្តិទូទាត់ប្រាក់ទាំងអស់")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getAllPayments() {
        List<PaymentDto> list = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកប្រវត្តិទូទាត់ប្រាក់ជោគជ័យ", list));
    }

    @GetMapping("/statement/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយករបាយការណ៍បង់ប្រាក់សរុបរបស់សិស្ស (Statement)")
    public ResponseEntity<ApiResponse<StudentStatementDto>> getStudentStatement(@PathVariable Long studentId) {
        StudentStatementDto statement = paymentService.getStudentStatement(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយករបាយការណ៍បង់ប្រាក់សិស្សជោគជ័យ", statement));
    }
}
