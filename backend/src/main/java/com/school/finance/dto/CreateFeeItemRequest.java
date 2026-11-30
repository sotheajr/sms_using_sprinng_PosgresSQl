package com.school.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateFeeItemRequest {

    @NotBlank(message = "សូមបញ្ចូលកូដថ្លៃសិក្សា/សេវាកម្ម")
    private String code;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះថ្លៃសិក្សាជាភាសាខ្មែរ")
    private String nameKm;

    private String nameEn;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទថ្លៃ (TUITION, SERVICE, UNIFORM, BOOK, OTHER)")
    private String feeType;

    @NotNull(message = "សូមបញ្ចូលចំនួនទឹកប្រាក់")
    @DecimalMin(value = "0.01", message = "ចំនួនទឹកប្រាក់ត្រូវតែធំជាង ០")
    private BigDecimal amount;

    private String currency = "USD";

    private Long gradeId;

    private String frequency = "MONTHLY";

    private Integer isActive = 1;

    public CreateFeeItemRequest() {}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKm() {
        return nameKm;
    }

    public void setNameKm(String nameKm) {
        this.nameKm = nameKm;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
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

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
