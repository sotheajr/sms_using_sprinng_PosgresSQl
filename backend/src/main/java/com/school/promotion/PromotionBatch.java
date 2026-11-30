package com.school.promotion;

import com.school.common.entity.BaseEntity;
import com.school.institution.academicyear.AcademicYear;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * អង្គភាពតំណាងឱ្យបាច់ដំណើរការឡើងថ្នាក់សិស្ស (PROMOTION_BATCH)
 */
@Entity
@Table(name = "PROMOTION_BATCH")
public class PromotionBatch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_year_id", nullable = false)
    private AcademicYear fromYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_year_id", nullable = false)
    private AcademicYear toYear;

    @Column(name = "pass_mark", nullable = false, precision = 5, scale = 2)
    private BigDecimal passMark = new BigDecimal("5.00");

    @Column(name = "batch_status", nullable = false, length = 20)
    private String status = "DRAFT"; // DRAFT, APPROVED, CANCELLED

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Nationalized
    @Column(name = "notes", length = 500)
    private String notes;

    public PromotionBatch() {}

    public AcademicYear getFromYear() {
        return fromYear;
    }

    public void setFromYear(AcademicYear fromYear) {
        this.fromYear = fromYear;
    }

    public AcademicYear getToYear() {
        return toYear;
    }

    public void setToYear(AcademicYear toYear) {
        this.toYear = toYear;
    }

    public BigDecimal getPassMark() {
        return passMark;
    }

    public void setPassMark(BigDecimal passMark) {
        this.passMark = passMark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
