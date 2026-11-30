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
@RequestMapping("/api/finance/invoices")
@Tag(name = "Finance - Invoices", description = "គ្រប់គ្រងវិក្កយបត្រ ការចេញជាក្រុមតាមថ្នាក់ និងការលុបចោល")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final SysUserRepository sysUserRepository;

    public InvoiceController(InvoiceService invoiceService, SysUserRepository sysUserRepository) {
        this.invoiceService = invoiceService;
        this.sysUserRepository = sysUserRepository;
    }

    private SysUser getCurrentUser(Authentication authentication) {
        if (authentication == null) return null;
        return sysUserRepository.findByUsernameAndIsDeleted(authentication.getName(), 0).orElse(null);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីវិក្កយបត្រ (ចម្រោះតាម ថ្នាក់, ខែ, ស្ថានភាព ឬ ហួសកាលកំណត់)")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getInvoices(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String billingMonth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean overdueOnly
    ) {
        List<InvoiceDto> list = invoiceService.getInvoices(classId, billingMonth, status, overdueOnly);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីវិក្កយបត្រជោគជ័យ", list));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតវិក្កយបត្រតាម ID")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceById(@PathVariable Long id) {
        InvoiceDto dto = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានវិក្កយបត្រជោគជ័យ", dto));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកបញ្ជីវិក្កយបត្ររបស់សិស្សជាក់លាក់")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getInvoicesByStudent(@PathVariable Long studentId) {
        List<InvoiceDto> list = invoiceService.getInvoicesByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកវិក្កយបត្រសិស្សជោគជ័យ", list));
    }

    @GetMapping("/student/{studentId}/outstanding")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT', 'CASHIER')")
    @Operation(summary = "ទាញយកវិក្កយបត្រនៅខ្វះរបស់សិស្ស (Unpaid/Partial)")
    public ResponseEntity<ApiResponse<List<InvoiceDto>>> getOutstandingInvoices(@PathVariable Long studentId) {
        List<InvoiceDto> list = invoiceService.getOutstandingInvoicesByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកវិក្កយបត្រនៅខ្វះជោគជ័យ", list));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "បង្កើតវិក្កយបត្រទោលសម្រាប់សិស្ស")
    public ResponseEntity<ApiResponse<InvoiceDto>> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest req,
            Authentication authentication
    ) {
        SysUser user = getCurrentUser(authentication);
        InvoiceDto created = invoiceService.createInvoice(req, user);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតវិក្កយបត្រជោគជ័យ", created));
    }

    @PostMapping("/bulk-generate")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "បង្កើតវិក្កយបត្រទាំងថ្នាក់ប្រចាំខែ (មិនបង្កើតស្ទួន)")
    public ResponseEntity<ApiResponse<BulkGenerateInvoicesResultDto>> bulkGenerateInvoices(
            @Valid @RequestBody BulkGenerateInvoicesRequest req,
            Authentication authentication
    ) {
        SysUser user = getCurrentUser(authentication);
        BulkGenerateInvoicesResultDto result = invoiceService.bulkGenerateInvoices(req, user);
        return ResponseEntity.ok(ApiResponse.ok(result.getMessage(), result));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    @Operation(summary = "លុបចោលវិក្កយបត្រជាមួយមូលហេតុ និងកត់ត្រាសវនកម្ម")
    public ResponseEntity<ApiResponse<InvoiceDto>> cancelInvoice(
            @PathVariable Long id,
            @Valid @RequestBody CancelInvoiceRequest req,
            Authentication authentication
    ) {
        SysUser user = getCurrentUser(authentication);
        InvoiceDto cancelled = invoiceService.cancelInvoice(id, req, user);
        return ResponseEntity.ok(ApiResponse.ok("លុបចោលវិក្កយបត្រជោគជ័យ", cancelled));
    }
}
