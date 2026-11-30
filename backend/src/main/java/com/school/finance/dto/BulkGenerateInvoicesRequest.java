package com.school.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class BulkGenerateInvoicesRequest {

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សា")
    private Long academicYearId;

    @NotBlank(message = "សូមជ្រើសរើសខែបង់ប្រាក់ (ឧ. 2026-11)")
    private String billingMonth;

    private LocalDate issueDate;

    private LocalDate dueDate;

    private List<Long> feeItemIds; // Optional: if empty, pick default tuition fee for the grade

    public BulkGenerateInvoicesRequest() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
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

    public List<Long> getFeeItemIds() {
        return feeItemIds;
    }

    public void setFeeItemIds(List<Long> feeItemIds) {
        this.feeItemIds = feeItemIds;
    }
}
