package com.school.pos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class OpenCashShiftRequest {
    @NotNull(message = "សូមបញ្ចូលចំនួនប្រាក់ដើមគ្រា")
    @DecimalMin(value = "0.0", message = "ប្រាក់ដើមគ្រាមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal openingCash = BigDecimal.ZERO;

    private String note;

    public OpenCashShiftRequest() {}

    public BigDecimal getOpeningCash() {
        return openingCash;
    }

    public void setOpeningCash(BigDecimal openingCash) {
        this.openingCash = openingCash;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
