package com.school.dashboard;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CashierDashboardDto {

    private BigDecimal todayCollectionTotal = BigDecimal.ZERO;
    private BigDecimal todayCashAmount = BigDecimal.ZERO;
    private BigDecimal todayBankAmount = BigDecimal.ZERO;
    private BigDecimal todayQrAmount = BigDecimal.ZERO;
    private long todayTransactionCount;

    private long unpaidInvoicesCount;
    private BigDecimal unpaidInvoicesTotal = BigDecimal.ZERO;

    private List<CashierRecentPaymentDto> recentPayments = new ArrayList<>();

    public CashierDashboardDto() {}

    public BigDecimal getTodayCollectionTotal() {
        return todayCollectionTotal;
    }

    public void setTodayCollectionTotal(BigDecimal todayCollectionTotal) {
        this.todayCollectionTotal = todayCollectionTotal;
    }

    public BigDecimal getTodayCashAmount() {
        return todayCashAmount;
    }

    public void setTodayCashAmount(BigDecimal todayCashAmount) {
        this.todayCashAmount = todayCashAmount;
    }

    public BigDecimal getTodayBankAmount() {
        return todayBankAmount;
    }

    public void setTodayBankAmount(BigDecimal todayBankAmount) {
        this.todayBankAmount = todayBankAmount;
    }

    public BigDecimal getTodayQrAmount() {
        return todayQrAmount;
    }

    public void setTodayQrAmount(BigDecimal todayQrAmount) {
        this.todayQrAmount = todayQrAmount;
    }

    public long getTodayTransactionCount() {
        return todayTransactionCount;
    }

    public void setTodayTransactionCount(long todayTransactionCount) {
        this.todayTransactionCount = todayTransactionCount;
    }

    public long getUnpaidInvoicesCount() {
        return unpaidInvoicesCount;
    }

    public void setUnpaidInvoicesCount(long unpaidInvoicesCount) {
        this.unpaidInvoicesCount = unpaidInvoicesCount;
    }

    public BigDecimal getUnpaidInvoicesTotal() {
        return unpaidInvoicesTotal;
    }

    public void setUnpaidInvoicesTotal(BigDecimal unpaidInvoicesTotal) {
        this.unpaidInvoicesTotal = unpaidInvoicesTotal;
    }

    public List<CashierRecentPaymentDto> getRecentPayments() {
        return recentPayments;
    }

    public void setRecentPayments(List<CashierRecentPaymentDto> recentPayments) {
        this.recentPayments = recentPayments;
    }
}
