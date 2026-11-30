package com.school.finance;

import com.school.common.dto.ApiResponse;
import com.school.finance.dto.CreateExpenseRequest;
import com.school.finance.dto.ExpenseDto;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    public ApiResponse<List<ExpenseDto>> getExpenses(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីចំណាយជោគជ័យ", expenseService.getAllExpenses(branchId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    public ApiResponse<ExpenseDto> createExpense(@Valid @RequestBody CreateExpenseRequest req,
                                                @RequestParam(required = false) Long branchId,
                                                Authentication auth) {
        String username = auth != null ? auth.getName() : "SYSTEM";
        return ApiResponse.ok("កត់ត្រាចំណាយថ្មីជោគជ័យ", expenseService.createExpense(req, branchId, username));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    public ApiResponse<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ApiResponse.ok("លុបចំណាយជោគជ័យ", null);
    }
}
