package com.school.inventory.dto;

import java.time.LocalDateTime;

public class StockMovementDto {
    private Long id;
    private Long itemId;
    private String itemSku;
    private String itemNameKm;
    private String movementType; // IN, OUT, ADJUST, POS_SALE, VOID
    private Integer qty;
    private Long supplierId;
    private String supplierNameKm;
    private String refNo;
    private LocalDateTime movedAt;
    private String movedBy;
    private String note;

    public StockMovementDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemSku() {
        return itemSku;
    }

    public void setItemSku(String itemSku) {
        this.itemSku = itemSku;
    }

    public String getItemNameKm() {
        return itemNameKm;
    }

    public void setItemNameKm(String itemNameKm) {
        this.itemNameKm = itemNameKm;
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

    public String getSupplierNameKm() {
        return supplierNameKm;
    }

    public void setSupplierNameKm(String supplierNameKm) {
        this.supplierNameKm = supplierNameKm;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }

    public void setMovedAt(LocalDateTime movedAt) {
        this.movedAt = movedAt;
    }

    public String getMovedBy() {
        return movedBy;
    }

    public void setMovedBy(String movedBy) {
        this.movedBy = movedBy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
