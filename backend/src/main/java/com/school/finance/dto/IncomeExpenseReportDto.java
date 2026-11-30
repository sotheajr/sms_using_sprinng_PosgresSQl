package com.school.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IncomeExpenseReportDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private String periodType; // DAY, MONTH, YEAR, CUSTOM

    private BigDecimal totalTuitionIncome = BigDecimal.ZERO;
    private BigDecimal totalPosIncome = BigDecimal.ZERO;
    private BigDecimal totalIncome = BigDecimal.ZERO;
    private BigDecimal totalExpense = BigDecimal.ZERO;
    private BigDecimal netProfit = BigDecimal.ZERO;

    private Integer totalTuitionTransactions = 0;
    private Integer totalPosSalesCount = 0;
    private Integer totalExpenseCount = 0;

    private List<CategoryBreakdownDto> categoryExpenses = new ArrayList<>();
    private List<PeriodTrendDto> trendData = new ArrayList<>();

    public IncomeExpenseReportDto() {}

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getPeriodType() {
        return periodType;
    }

    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }

    public BigDecimal getTotalTuitionIncome() {
        return totalTuitionIncome;
    }

    public void setTotalTuitionIncome(BigDecimal totalTuitionIncome) {
        this.totalTuitionIncome = totalTuitionIncome;
    }

    public BigDecimal getTotalPosIncome() {
        return totalPosIncome;
    }

    public void setTotalPosIncome(BigDecimal totalPosIncome) {
        this.totalPosIncome = totalPosIncome;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public BigDecimal getNetProfit() {
        return netProfit;
    }

    public void setNetProfit(BigDecimal netProfit) {
        this.netProfit = netProfit;
    }

    public Integer getTotalTuitionTransactions() {
        return totalTuitionTransactions;
    }

    public void setTotalTuitionTransactions(Integer totalTuitionTransactions) {
        this.totalTuitionTransactions = totalTuitionTransactions;
    }

    public Integer getTotalPosSalesCount() {
        return totalPosSalesCount;
    }

    public void setTotalPosSalesCount(Integer totalPosSalesCount) {
        this.totalPosSalesCount = totalPosSalesCount;
    }

    public Integer getTotalExpenseCount() {
        return totalExpenseCount;
    }

    public void setTotalExpenseCount(Integer totalExpenseCount) {
        this.totalExpenseCount = totalExpenseCount;
    }

    public List<CategoryBreakdownDto> getCategoryExpenses() {
        return categoryExpenses;
    }

    public void setCategoryExpenses(List<CategoryBreakdownDto> categoryExpenses) {
        this.categoryExpenses = categoryExpenses;
    }

    public List<PeriodTrendDto> getTrendData() {
        return trendData;
    }

    public void setTrendData(List<PeriodTrendDto> trendData) {
        this.trendData = trendData;
    }

    // Inner DTO for category breakdown
    public static class CategoryBreakdownDto {
        private String category;
        private String categoryNameKm;
        private BigDecimal amount;
        private Double percentage;

        public CategoryBreakdownDto() {}

        public CategoryBreakdownDto(String category, String categoryNameKm, BigDecimal amount, Double percentage) {
            this.category = category;
            this.categoryNameKm = categoryNameKm;
            this.amount = amount;
            this.percentage = percentage;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getCategoryNameKm() {
            return categoryNameKm;
        }

        public void setCategoryNameKm(String categoryNameKm) {
            this.categoryNameKm = categoryNameKm;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }
    }

    // Inner DTO for trend
    public static class PeriodTrendDto {
        private String label; // e.g. "2026-11-20" or "Nov 2026"
        private BigDecimal tuitionIncome = BigDecimal.ZERO;
        private BigDecimal posIncome = BigDecimal.ZERO;
        private BigDecimal totalIncome = BigDecimal.ZERO;
        private BigDecimal expense = BigDecimal.ZERO;
        private BigDecimal netProfit = BigDecimal.ZERO;

        public PeriodTrendDto() {}

        public PeriodTrendDto(String label, BigDecimal tuitionIncome, BigDecimal posIncome, BigDecimal totalIncome, BigDecimal expense, BigDecimal netProfit) {
            this.label = label;
            this.tuitionIncome = tuitionIncome;
            this.posIncome = posIncome;
            this.totalIncome = totalIncome;
            this.expense = expense;
            this.netProfit = netProfit;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public BigDecimal getTuitionIncome() {
            return tuitionIncome;
        }

        public void setTuitionIncome(BigDecimal tuitionIncome) {
            this.tuitionIncome = tuitionIncome;
        }

        public BigDecimal getPosIncome() {
            return posIncome;
        }

        public void setPosIncome(BigDecimal posIncome) {
            this.posIncome = posIncome;
        }

        public BigDecimal getTotalIncome() {
            return totalIncome;
        }

        public void setTotalIncome(BigDecimal totalIncome) {
            this.totalIncome = totalIncome;
        }

        public BigDecimal getExpense() {
            return expense;
        }

        public void setExpense(BigDecimal expense) {
            this.expense = expense;
        }

        public BigDecimal getNetProfit() {
            return netProfit;
        }

        public void setNetProfit(BigDecimal netProfit) {
            this.netProfit = netProfit;
        }
    }
}
