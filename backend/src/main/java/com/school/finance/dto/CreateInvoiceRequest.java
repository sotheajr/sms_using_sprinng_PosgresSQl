package com.school.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class CreateInvoiceRequest {

    @NotNull(message = "សូមជ្រើសរើសសិស្ស/ការចុះឈ្មោះ (Enrollment)")
    private Long enrollmentId;

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សា")
    private Long academicYearId;

    @NotBlank(message = "សូមជ្រើសរើសខែបង់ប្រាក់ (ឧ. 2026-11)")
    private String billingMonth;

    private LocalDate issueDate;

    private LocalDate dueDate;

    private Long discountId;

    @NotEmpty(message = "សូមជ្រើសរើសមុខទំនិញ/សេវាកម្មយ៉ាងហោចមួយ")
    private List<Long> feeItemIds;

    public CreateInvoiceRequest() {}

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public void setBillingMonth(String billingMonth) {
        this.billingMonth = billingMonth;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getDiscountId() {
        return discountId;
    }

    public void setDiscountId(Long discountId) {
        this.discountId = discountId;
    }

    public List<Long> getFeeItemIds() {
        return feeItemIds;
    }

    public void setFeeItemIds(List<Long> feeItemIds) {
        this.feeItemIds = feeItemIds;
    }
}
