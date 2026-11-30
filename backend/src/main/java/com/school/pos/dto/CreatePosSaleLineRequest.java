package com.school.pos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreatePosSaleLineRequest {
    @NotNull(message = "សូមជ្រើសរើសទំនិញ")
    private Long itemId;

    @NotNull(message = "សូមបញ្ចូលចំនួន")
    @Min(value = 1, message = "ចំនួនទំនិញត្រូវតែចាប់ពី 1 ឡើងទៅ")
    private Integer qty;

    @DecimalMin(value = "0.0", message = "ការបញ្ចុះតម្លៃមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal discount = BigDecimal.ZERO;

    public CreatePosSaleLineRequest() {}

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
}
