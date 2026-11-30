package com.school.pos;

import com.school.common.entity.BaseEntity;
import com.school.student.Student;
import com.school.user.SysUser;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * វិក្កយបត្រលក់ POS (POS_SALE)
 */
@Entity
@Table(name = "pos_sale")
public class PosSale extends BaseEntity {

    @Column(name = "sale_no", length = 50, nullable = false, unique = true)
    private String saleNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    private SysUser cashier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    private CashShift shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount", precision = 12, scale = 2, nullable = false)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "paid", precision = 12, scale = 2, nullable = false)
    private BigDecimal paid = BigDecimal.ZERO;

    @Column(name = "change_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal changeAmount = BigDecimal.ZERO;

    @Column(name = "payment_method", length = 20, nullable = false)
    private String paymentMethod = "CASH"; // CASH, BANK, QR

    @Column(name = "sale_status", length = 20, nullable = false)
    private String saleStatus = "COMPLETED"; // COMPLETED, VOIDED

    @Nationalized
    @Column(name = "void_reason", length = 255)
    private String voidReason;

    @Column(name = "voided_by")
    private Long voidedBy;

    @Column(name = "voided_at")
    private LocalDateTime voidedAt;

    @Nationalized
    @Column(name = "notes", length = 255)
    private String notes;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PosSaleLine> lines = new ArrayList<>();

    public PosSale() {}

    public String getSaleNo() {
        return saleNo;
    }

    public void setSaleNo(String saleNo) {
        this.saleNo = saleNo;
    }

    public SysUser getCashier() {
        return cashier;
    }

    public void setCashier(SysUser cashier) {
        this.cashier = cashier;
    }

    public CashShift getShift() {
        return shift;
    }

    public void setShift(CashShift shift) {
        this.shift = shift;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getPaid() {
        return paid;
    }

    public void setPaid(BigDecimal paid) {
        this.paid = paid;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getSaleStatus() {
        return saleStatus;
    }

    public void setSaleStatus(String saleStatus) {
        this.saleStatus = saleStatus;
    }

    public String getVoidReason() {
        return voidReason;
    }

    public void setVoidReason(String voidReason) {
        this.voidReason = voidReason;
    }

    public Long getVoidedBy() {
        return voidedBy;
    }

    public void setVoidedBy(Long voidedBy) {
        this.voidedBy = voidedBy;
    }

    public LocalDateTime getVoidedAt() {
        return voidedAt;
    }

    public void setVoidedAt(LocalDateTime voidedAt) {
        this.voidedAt = voidedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<PosSaleLine> getLines() {
        return lines;
    }

    public void setLines(List<PosSaleLine> lines) {
        this.lines = lines;
    }

    public void addLine(PosSaleLine line) {
        lines.add(line);
        line.setSale(this);
    }
}
