package com.school.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreatePaymentRequest {

    @NotNull(message = "សូមជ្រើសរើសវិក្កយបត្រដែលត្រូវទូទាត់")
    private Long invoiceId;

    @NotNull(message = "សូមបញ្ចូលចំនួនទឹកប្រាក់ទូទាត់")
    @DecimalMin(value = "0.01", message = "ចំនួនទឹកប្រាក់ត្រូវតែធំជាង ០")
    private BigDecimal amount;

    private String currency = "USD";

    @NotBlank(message = "សូមជ្រើសរើសវិធីសាស្ត្រទូទាត់ (CASH, BANK, QR)")
    private String paymentMethod; // CASH, BANK, QR

    private String note;

    public CreatePaymentRequest() {}

    public CreatePaymentRequest(Long invoiceId, BigDecimal amount, String paymentMethod, String note) {
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.note = note;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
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

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
