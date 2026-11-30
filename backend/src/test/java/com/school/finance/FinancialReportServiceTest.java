package com.school.finance;

import com.school.finance.dto.IncomeExpenseReportDto;
import com.school.pos.PosSale;
import com.school.pos.PosSaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialReportServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PosSaleRepository posSaleRepository;
    @Mock
    private ExpenseRepository expenseRepository;

    private FinancialReportService financialReportService;

    @BeforeEach
    void setUp() {
        financialReportService = new FinancialReportService(
                paymentRepository,
                posSaleRepository,
                expenseRepository
        );
    }

    @Test
    @DisplayName("របាយការណ៍ចំណូលចំណាយបូកទាំងថ្លៃសិក្សា + POS ត្រឹមត្រូវ")
    void getIncomeExpenseReport_aggregatesTuitionPosAndExpenses() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);

        // 1. Mock Tuition Payments ($80 + $95 = $175)
        Payment p1 = new Payment();
        p1.setAmount(new BigDecimal("80.00")); // STU-1: Tuition $45 + Bus $35
        p1.setPaidAt(LocalDateTime.of(2026, 11, 10, 10, 0));

        Payment p2 = new Payment();
        p2.setAmount(new BigDecimal("95.00")); // STU-2: Tuition $45 + Day Care $50
        p2.setPaidAt(LocalDateTime.of(2026, 11, 12, 14, 0));

        when(paymentRepository.findPaymentsBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(p1, p2));

        // 2. Mock POS Sales ($30 + $15 = $45)
        PosSale s1 = new PosSale();
        s1.setTotal(new BigDecimal("30.00"));
        s1.setCreatedAt(LocalDateTime.of(2026, 11, 15, 9, 30));

        PosSale s2 = new PosSale();
        s2.setTotal(new BigDecimal("15.00"));
        s2.setCreatedAt(LocalDateTime.of(2026, 11, 18, 11, 0));

        when(posSaleRepository.findCompletedSalesBetween(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(s1, s2));

        // 3. Mock Expenses ($120 utility + $45 office = $165)
        Expense e1 = new Expense();
        e1.setCategory("UTILITY");
        e1.setAmount(new BigDecimal("120.00"));
        e1.setExpenseDate(LocalDate.of(2026, 11, 15));

        Expense e2 = new Expense();
        e2.setCategory("OFFICE_SUPPLIES");
        e2.setAmount(new BigDecimal("45.00"));
        e2.setExpenseDate(LocalDate.of(2026, 11, 20));

        when(expenseRepository.findExpensesBetween(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(e1, e2));

        // Call report
        IncomeExpenseReportDto report = financialReportService.getIncomeExpenseReport(start, end, "MONTH", 1L);

        assertNotNull(report);
        assertEquals(new BigDecimal("175.00"), report.getTotalTuitionIncome());
        assertEquals(new BigDecimal("45.00"), report.getTotalPosIncome());

        // Total Income = 175 + 45 = 220
        assertEquals(new BigDecimal("220.00"), report.getTotalIncome());

        // Total Expense = 120 + 45 = 165
        assertEquals(new BigDecimal("165.00"), report.getTotalExpense());

        // Net Profit = 220 - 165 = 55
        assertEquals(new BigDecimal("55.00"), report.getNetProfit());

        // Category Breakdown
        assertEquals(2, report.getCategoryExpenses().size());
        assertEquals("UTILITY", report.getCategoryExpenses().get(0).getCategory());
        assertEquals(new BigDecimal("120.00"), report.getCategoryExpenses().get(0).getAmount());
    }
}
