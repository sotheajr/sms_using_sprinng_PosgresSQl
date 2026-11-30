package com.school.library.dto;

import java.math.BigDecimal;

public class ReturnBookRequest {

    private BigDecimal fineAmount;
    private String note;

    public ReturnBookRequest() {
    }

    public BigDecimal getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(BigDecimal fineAmount) {
        this.fineAmount = fineAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
