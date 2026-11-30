package com.school.promotion;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreatePromotionBatchRequest {

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សាចាស់ (fromYearId)")
    private Long fromYearId;

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សាថ្មី (toYearId)")
    private Long toYearId;

    private BigDecimal passMark; // Optional, default 5.00
    private String notes;
    private Long branchId;

    public CreatePromotionBatchRequest() {}

    public Long getFromYearId() {
        return fromYearId;
    }

    public void setFromYearId(Long fromYearId) {
        this.fromYearId = fromYearId;
    }

    public Long getToYearId() {
        return toYearId;
    }

    public void setToYearId(Long toYearId) {
        this.toYearId = toYearId;
    }

    public BigDecimal getPassMark() {
        return passMark;
    }

    public void setPassMark(BigDecimal passMark) {
        this.passMark = passMark;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
