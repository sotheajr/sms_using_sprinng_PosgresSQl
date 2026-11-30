package com.school.finance;

import com.school.common.entity.BaseEntity;
import com.school.user.SysUser;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * អង្គភាពតំណាងឱ្យការទូទាត់ប្រាក់ និងបង្កាន់ដៃ (PAYMENT)
 */
@Entity
@Table(name = "PAYMENT")
public class Payment extends BaseEntity {

    @Column(name = "receipt_no", length = 50, nullable = false, unique = true)
    private String receiptNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 10, nullable = false)
    private String currency = "USD";

    @Column(name = "exchange_rate", precision = 10, scale = 2, nullable = false)
    private BigDecimal exchangeRate = new BigDecimal("4100.00");

    @Column(name = "amount_khr", precision = 15, scale = 2)
    private BigDecimal amountKhr;

    @Column(name = "payment_method", length = 20, nullable = false)
    private String paymentMethod; // CASH, BANK, QR

    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by")
    private SysUser receivedBy;

    @Nationalized
    @Column(name = "note", length = 500)
    private String note;

    public Payment() {}

    public String getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(String receiptNo) {
        this.receiptNo = receiptNo;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public BigDecimal getAmountKhr() {
        return amountKhr;
    }

    public void setAmountKhr(BigDecimal amountKhr) {
        this.amountKhr = amountKhr;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public SysUser getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(SysUser receivedBy) {
        this.receivedBy = receivedBy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
