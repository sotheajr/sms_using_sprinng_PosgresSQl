package com.school.pos;

import com.school.common.dto.ApiResponse;
import com.school.pos.dto.*;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pos")
public class PosController {

    private final PosService posService;
    private final CashShiftService cashShiftService;
    private final SysUserRepository sysUserRepository;

    public PosController(PosService posService,
                         CashShiftService cashShiftService,
                         SysUserRepository sysUserRepository) {
        this.posService = posService;
        this.cashShiftService = cashShiftService;
        this.sysUserRepository = sysUserRepository;
    }

    private SysUser getCurrentUser(Authentication authentication) {
        if (authentication == null) return null;
        return sysUserRepository.findByUsernameAndIsDeleted(authentication.getName(), 0).orElse(null);
    }

    // ==========================================
    // CASH SHIFTS
    // ==========================================
    @GetMapping("/shifts/current")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<CashShiftDto> getCurrentShift(Authentication auth) {
        SysUser user = getCurrentUser(auth);
        Long cashierId = user != null ? user.getId() : 1L;
        return ApiResponse.ok("ទាញយកវេនគិតលុយបច្ចុប្បន្នជោគជ័យ",
                cashShiftService.getCurrentOpenShift(cashierId).orElse(null));
    }

    @GetMapping("/shifts")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<List<CashShiftDto>> getAllShifts(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីវេនគិតលុយជោគជ័យ", cashShiftService.getAllShifts(branchId));
    }

    @PostMapping("/shifts/open")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<CashShiftDto> openShift(@Valid @RequestBody OpenCashShiftRequest req,
                                              @RequestParam(required = false) Long branchId,
                                              Authentication auth) {
        SysUser user = getCurrentUser(auth);
        Long cashierId = user != null ? user.getId() : 1L;
        return ApiResponse.ok("បើកវេនគិតលុយថ្មីជោគជ័យ", cashShiftService.openShift(req, cashierId, branchId));
    }

    @PostMapping("/shifts/{id}/close")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<CashShiftDto> closeShift(@PathVariable Long id,
                                               @Valid @RequestBody CloseCashShiftRequest req,
                                               Authentication auth) {
        SysUser user = getCurrentUser(auth);
        Long cashierId = user != null ? user.getId() : 1L;
        return ApiResponse.ok("បិទវេនគិតលុយជោគជ័យ", cashShiftService.closeShift(id, req, cashierId));
    }

    // ==========================================
    // SALES
    // ==========================================
    @PostMapping("/sales")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<PosSaleDto> createSale(@Valid @RequestBody CreatePosSaleRequest req,
                                             @RequestParam(required = false) Long branchId,
                                             Authentication auth) {
        SysUser user = getCurrentUser(auth);
        Long cashierId = user != null ? user.getId() : 1L;
        return ApiResponse.ok("កត់ត្រាការលក់ POS ជោគជ័យ", posService.createSale(req, cashierId, branchId));
    }

    @GetMapping("/sales")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<List<PosSaleDto>> getAllSales(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីវិក្កយបត្រលក់ជោគជ័យ", posService.getAllSales(branchId));
    }

    @GetMapping("/sales/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<PosSaleDto> getSaleById(@PathVariable Long id) {
        return ApiResponse.ok("ទាញយកព័ត៌មានវិក្កយបត្រជោគជ័យ", posService.getSaleById(id));
    }

    @GetMapping("/sales/{id}/receipt")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<PosReceiptDto> getReceipt(@PathVariable Long id) {
        return ApiResponse.ok("ទាញយកបង្កាន់ដៃ POS ជោគជ័យ", posService.getReceipt(id));
    }

    @PostMapping("/sales/{id}/void")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER', 'CASHIER', 'ACCOUNTANT')")
    public ApiResponse<PosSaleDto> voidSale(@PathVariable Long id,
                                           @Valid @RequestBody VoidSaleRequest req,
                                           Authentication auth) {
        SysUser user = getCurrentUser(auth);
        Long userId = user != null ? user.getId() : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";
        return ApiResponse.ok("លុបចោលវិក្កយបត្រ (Void) និងសងស្តុកជោគជ័យ", posService.voidSale(id, req, userId, username));
    }
}
