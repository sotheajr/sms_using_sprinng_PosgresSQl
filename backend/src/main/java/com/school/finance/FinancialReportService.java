package com.school.finance;

import com.school.finance.dto.IncomeExpenseReportDto;
import com.school.finance.dto.IncomeExpenseReportDto.CategoryBreakdownDto;
import com.school.finance.dto.IncomeExpenseReportDto.PeriodTrendDto;
import com.school.pos.PosSale;
import com.school.pos.PosSaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FinancialReportService {

    private final PaymentRepository paymentRepository;
    private final PosSaleRepository posSaleRepository;
    private final ExpenseRepository expenseRepository;

    public FinancialReportService(PaymentRepository paymentRepository,
                                  PosSaleRepository posSaleRepository,
                                  ExpenseRepository expenseRepository) {
        this.paymentRepository = paymentRepository;
        this.posSaleRepository = posSaleRepository;
        this.expenseRepository = expenseRepository;
    }

    @Transactional(readOnly = true)
    public IncomeExpenseReportDto getIncomeExpenseReport(LocalDate startDate, LocalDate endDate, String periodType, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(23, 59, 59);

        // 1. Tuition & Services Payments (Step 10, including bus and day care fees)
        List<Payment> payments = paymentRepository.findPaymentsBetween(startDateTime, endDateTime);
        BigDecimal totalTuition = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. POS Sales (Step 12)
        List<PosSale> posSales = posSaleRepository.findCompletedSalesBetween(bId, startDateTime, endDateTime);
        BigDecimal totalPos = posSales.stream()
                .map(PosSale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total Income
        BigDecimal totalIncome = totalTuition.add(totalPos);

        // 3. Manual Expenses (Step 12)
        List<Expense> expenses = expenseRepository.findExpensesBetween(bId, start, end);
        BigDecimal totalExpense = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Net Profit
        BigDecimal netProfit = totalIncome.subtract(totalExpense);

        // 5. Category Breakdown for Expenses
        Map<String, BigDecimal> categoryMap = new HashMap<>();
        for (Expense exp : expenses) {
            String cat = exp.getCategory() != null ? exp.getCategory().toUpperCase() : "OTHER";
            categoryMap.put(cat, categoryMap.getOrDefault(cat, BigDecimal.ZERO).add(exp.getAmount()));
        }

        List<CategoryBreakdownDto> categoryBreakdowns = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : categoryMap.entrySet()) {
            Double pct = 0.0;
            if (totalExpense.compareTo(BigDecimal.ZERO) > 0) {
                pct = entry.getValue().divide(totalExpense, 4, RoundingMode.HALF_UP).doubleValue() * 100.0;
            }
            categoryBreakdowns.add(new CategoryBreakdownDto(
                    entry.getKey(),
                    ExpenseService.getCategoryKhmerName(entry.getKey()),
                    entry.getValue(),
                    Math.round(pct * 10.0) / 10.0
            ));
        }
        categoryBreakdowns.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));

        // 6. Timeline Trend Data (Daily breakdown across the range)
        Map<String, PeriodTrendDto> trendMap = new LinkedHashMap<>();
        LocalDate cur = start;
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (!cur.isAfter(end)) {
            String key = cur.format(df);
            trendMap.put(key, new PeriodTrendDto(key, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
            cur = cur.plusDays(1);
        }

        for (Payment p : payments) {
            String key = p.getPaidAt().toLocalDate().format(df);
            PeriodTrendDto t = trendMap.get(key);
            if (t != null) {
                t.setTuitionIncome(t.getTuitionIncome().add(p.getAmount()));
                t.setTotalIncome(t.getTotalIncome().add(p.getAmount()));
                t.setNetProfit(t.getTotalIncome().subtract(t.getExpense()));
            }
        }

        for (PosSale s : posSales) {
            String key = s.getCreatedAt().toLocalDate().format(df);
            PeriodTrendDto t = trendMap.get(key);
            if (t != null) {
                t.setPosIncome(t.getPosIncome().add(s.getTotal()));
                t.setTotalIncome(t.getTotalIncome().add(s.getTotal()));
                t.setNetProfit(t.getTotalIncome().subtract(t.getExpense()));
            }
        }

        for (Expense e : expenses) {
            String key = e.getExpenseDate().format(df);
            PeriodTrendDto t = trendMap.get(key);
            if (t != null) {
                t.setExpense(t.getExpense().add(e.getAmount()));
                t.setNetProfit(t.getTotalIncome().subtract(t.getExpense()));
            }
        }

        IncomeExpenseReportDto report = new IncomeExpenseReportDto();
        report.setStartDate(start);
        report.setEndDate(end);
        report.setPeriodType(periodType != null ? periodType : "CUSTOM");
        report.setTotalTuitionIncome(totalTuition);
        report.setTotalPosIncome(totalPos);
        report.setTotalIncome(totalIncome);
        report.setTotalExpense(totalExpense);
        report.setNetProfit(netProfit);
        report.setTotalTuitionTransactions(payments.size());
        report.setTotalPosSalesCount(posSales.size());
        report.setTotalExpenseCount(expenses.size());
        report.setCategoryExpenses(categoryBreakdowns);
        report.setTrendData(new ArrayList<>(trendMap.values()));

        return report;
    }
}
