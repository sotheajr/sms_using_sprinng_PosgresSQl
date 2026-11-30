package com.school.pos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class CreatePosSaleRequest {
    private Long shiftId;
    private Long studentId;

    @NotEmpty(message = "សូមជ្រើសរើសទំនិញយ៉ាងហោចណាស់មួយមុខ")
    @Valid
    private List<CreatePosSaleLineRequest> items;

    @DecimalMin(value = "0.0", message = "ការបញ្ចុះតម្លៃមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal discount = BigDecimal.ZERO;

    @NotNull(message = "សូមបញ្ចូលចំនួនប្រាក់បានទទួល")
    @DecimalMin(value = "0.0", message = "ចំនួនប្រាក់បានទទួលមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal paid;

    private String paymentMethod = "CASH"; // CASH, BANK, QR
    private String notes;

    public CreatePosSaleRequest() {}

    public Long getShiftId() {
        return shiftId;
    }

    public void setShiftId(Long shiftId) {
        this.shiftId = shiftId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public List<CreatePosSaleLineRequest> getItems() {
        return items;
    }

    public void setItems(List<CreatePosSaleLineRequest> items) {
        this.items = items;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getPaid() {
        return paid;
    }

    public void setPaid(BigDecimal paid) {
        this.paid = paid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
