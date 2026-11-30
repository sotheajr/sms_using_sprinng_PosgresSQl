package com.school.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateDiscountRuleRequest {

    @NotBlank(message = "សូមបញ្ចូលកូដបញ្ចុះតម្លៃ")
    private String code;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះច្បាប់បញ្ចុះតម្លៃ")
    private String name;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទបញ្ចុះតម្លៃ (PERCENT ឬ FIXED)")
    private String discountType;

    @NotNull(message = "សូមបញ្ចូលតម្លៃបញ្ចុះ")
    @DecimalMin(value = "0.01", message = "តម្លៃបញ្ចុះត្រូវតែធំជាង ០")
    private BigDecimal discountValue;

    private String currency = "USD";

    private String description;

    private Integer isActive = 1;

    public CreateDiscountRuleRequest() {}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
