package com.school.finance;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ចំណាយទូទៅ (EXPENSE)
 * ប្រភេទចំណាយ៖ UTILITY (ទឹក/ភ្លើង/អ៊ីនធឺណិត), MAINTENANCE (ជួសជុល/ថែទាំ), OFFICE_SUPPLIES (សម្ភារៈការិយាល័យ),
 * SALARY (ប្រាក់បៀវត្ស), EVENT (កម្មវិធីសាលា), TRANSPORT (ប្រេងឥន្ធនៈ/ថែទាំឡាន), OTHER (ចំណាយផ្សេងៗ)
 */
@Entity
@Table(name = "expense")
public class Expense extends BaseEntity {

    @Column(name = "expense_no", length = 50, nullable = false, unique = true)
    private String expenseNo;

    @Column(name = "category", length = 50, nullable = false)
    private String category;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "currency", length = 10, nullable = false)
    private String currency = "USD";

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Nationalized
    @Column(name = "description", length = 500, nullable = false)
    private String description;

    @Column(name = "attachment", length = 255)
    private String attachment;

    @Nationalized
    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    public Expense() {}

    public String getExpenseNo() {
        return expenseNo;
    }

    public void setExpenseNo(String expenseNo) {
        this.expenseNo = expenseNo;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
}
