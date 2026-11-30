package com.school.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateStockMovementRequest {
    @NotNull(message = "សូមជ្រើសរើសទំនិញ")
    private Long itemId;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទចលនា (IN, OUT, ADJUST)")
    private String movementType; // IN, OUT, ADJUST

    @NotNull(message = "សូមបញ្ចូលចំនួន")
    @Min(value = 1, message = "ចំនួនត្រូវតែធំជាង 0")
    private Integer qty;

    private Long supplierId;
    private String refNo;
    private String note;

    public CreateStockMovementRequest() {}

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
