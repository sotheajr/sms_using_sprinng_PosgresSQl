package com.school.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateItemRequest {
    @NotBlank(message = "សូមបញ្ចូលលេខកូដសម្គាល់ SKU")
    private String sku;

    private String barcode;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះទំនិញជាភាសាខ្មែរ")
    private String nameKm;

    private String nameEn;

    @NotNull(message = "សូមជ្រើសរើសប្រភេទសម្ភារៈ")
    private Long categoryId;

    @NotBlank(message = "សូមបញ្ចូលឯកតា (គិតជា កំប្លេ, ក្បាល, ប្រអប់...)")
    private String unit;

    @NotNull(message = "សូមបញ្ចូលថ្លៃដើម")
    @DecimalMin(value = "0.0", message = "ថ្លៃដើមមិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal costPrice = BigDecimal.ZERO;

    @NotNull(message = "សូមបញ្ចូលតម្លៃលក់")
    @DecimalMin(value = "0.0", message = "តម្លៃលក់មិនអាចអវិជ្ជមានបានទេ")
    private BigDecimal price = BigDecimal.ZERO;

    @Min(value = 0, message = "ចំនួនស្តុកដំបូងមិនអាចអវិជ្ជមានបានទេ")
    private Integer initialStock = 0;

    @Min(value = 0, message = "កម្រិតស្តុកអប្បបរមាមិនអាចអវិជ្ជមានបានទេ")
    private Integer minQty = 5;

    private String imageUrl;
    private Integer isActive = 1;

    public CreateItemRequest() {}

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getInitialStock() {
        return initialStock;
    }

    public void setInitialStock(Integer initialStock) {
        this.initialStock = initialStock;
    }

    public Integer getMinQty() {
        return minQty;
    }

    public void setMinQty(Integer minQty) {
        this.minQty = minQty;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
