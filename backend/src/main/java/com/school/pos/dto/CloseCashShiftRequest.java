package com.school.pos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CloseCashShiftRequest {
    @NotNull(message = "សូមបញ្ចូលចំនួនប្រាក់រាប់ជាក់ស្តែង")
    @DecimalMin(value = "0.0", message = "ប្រាក់រាប់ជាក់ស្តែងមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal countedCash;

    private String note;

    public CloseCashShiftRequest() {}

    public BigDecimal getCountedCash() {
        return countedCash;
    }

    public void setCountedCash(BigDecimal countedCash) {
        this.countedCash = countedCash;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
