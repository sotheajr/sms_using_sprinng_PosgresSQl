package com.school.promotion;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.entity.BaseEntity;
import com.school.student.Enrollment;
import com.school.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

/**
 * អង្គភាពតំណាងឱ្យសេចក្តីសម្រេចឡើងថ្នាក់សម្រាប់សិស្សម្នាក់ៗ (PROMOTION_ITEM)
 */
@Entity
@Table(name = "PROMOTION_ITEM")
public class PromotionItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private PromotionBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_class_id", nullable = false)
    private SchoolClass fromClass;

    @Column(name = "yearly_average", precision = 5, scale = 2)
    private BigDecimal yearlyAverage;

    @Column(name = "yearly_rank")
    private Integer yearlyRank;

    @Column(name = "decision", nullable = false, length = 20)
    private String decision; // PROMOTE, RETAIN, GRADUATE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_class_id")
    private SchoolClass targetClass;

    @Nationalized
    @Column(name = "notes", length = 255)
    private String notes;

    public PromotionItem() {}

    public PromotionBatch getBatch() {
        return batch;
    }

    public void setBatch(PromotionBatch batch) {
        this.batch = batch;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public SchoolClass getFromClass() {
        return fromClass;
    }

    public void setFromClass(SchoolClass fromClass) {
        this.fromClass = fromClass;
    }

    public BigDecimal getYearlyAverage() {
        return yearlyAverage;
    }

    public void setYearlyAverage(BigDecimal yearlyAverage) {
        this.yearlyAverage = yearlyAverage;
    }

    public Integer getYearlyRank() {
        return yearlyRank;
    }

    public void setYearlyRank(Integer yearlyRank) {
        this.yearlyRank = yearlyRank;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public SchoolClass getTargetClass() {
        return targetClass;
    }

    public void setTargetClass(SchoolClass targetClass) {
        this.targetClass = targetClass;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
