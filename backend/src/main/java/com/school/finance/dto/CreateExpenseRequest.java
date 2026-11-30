package com.school.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateExpenseRequest {
    @NotBlank(message = "សូមជ្រើសរើសប្រភេទចំណាយ")
    private String category; // UTILITY, MAINTENANCE, OFFICE_SUPPLIES, SALARY, EVENT, TRANSPORT, OTHER

    @NotNull(message = "សូមបញ្ចូលចំនួនទឹកប្រាក់")
    @DecimalMin(value = "0.01", message = "ចំនួនទឹកប្រាក់ត្រូវតែធំជាង 0")
    private BigDecimal amount;

    private String currency = "USD";

    @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទចំណាយ")
    private LocalDate expenseDate;

    @NotBlank(message = "សូមបញ្ចូលបរិយាយនៃការចំណាយ")
    private String description;

    private String attachment;
    private String approvedBy;

    public CreateExpenseRequest() {}

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
}
