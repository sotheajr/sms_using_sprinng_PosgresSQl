package com.school.finance;

import com.school.common.dto.ApiResponse;
import com.school.finance.dto.IncomeExpenseReportDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/finance/reports")
public class FinancialReportController {

    private final FinancialReportService financialReportService;

    public FinancialReportController(FinancialReportService financialReportService) {
        this.financialReportService = financialReportService;
    }

    @GetMapping("/income-expense")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACCOUNTANT')")
    public ApiResponse<IncomeExpenseReportDto> getIncomeExpenseReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "CUSTOM") String periodType,
            @RequestParam(required = false) Long branchId
    ) {
        return ApiResponse.ok("ទាញយករបាយការណ៍ចំណូល-ចំណាយជោគជ័យ",
                financialReportService.getIncomeExpenseReport(startDate, endDate, periodType, branchId));
    }
}
