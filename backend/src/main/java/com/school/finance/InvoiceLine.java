package com.school.finance;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

/**
 * អង្គភាពតំណាងឱ្យបន្ទាត់វិក្កយបត្រ (INVOICE_LINE)
 * រចនាឡើងដើម្បីឱ្យថ្លៃឡានក្រុង និងថ្លៃមើលថែក្មេង (Bus & Daycare) អាចបន្ថែមបន្ទាត់បានក្នុង Step 11
 */
@Entity
@Table(name = "INVOICE_LINE")
public class InvoiceLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_item_id")
    private FeeItem feeItem;

    @Column(name = "service_type", length = 50, nullable = false)
    private String serviceType = "TUITION"; // TUITION, SERVICE, UNIFORM, BOOK, BUS, DAYCARE, OTHER

    @Column(name = "reference_id")
    private Long referenceId; // Hook for Step 11 (e.g. bus_subscription_id, daycare_id)

    @Nationalized
    @Column(name = "description", length = 500, nullable = false)
    private String description;

    @Column(name = "quantity", precision = 8, scale = 2, nullable = false)
    private BigDecimal quantity = BigDecimal.ONE;

    @Column(name = "unit_price", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 10, nullable = false)
    private String currency = "USD";

    public InvoiceLine() {}

    public InvoiceLine(FeeItem feeItem, String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal amount, String currency) {
        this.feeItem = feeItem;
        this.serviceType = feeItem != null ? feeItem.getFeeType() : "OTHER";
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
        this.currency = currency;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public FeeItem getFeeItem() {
        return feeItem;
    }

    public void setFeeItem(FeeItem feeItem) {
        this.feeItem = feeItem;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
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
}
