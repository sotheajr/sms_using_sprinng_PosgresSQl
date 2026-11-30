package com.school.score;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.entity.BaseEntity;
import com.school.student.Enrollment;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * អង្គភាពតំណាងឱ្យលទ្ធផលរួម និងចំណាត់ថ្នាក់សិស្ស (RESULT_SUMMARY)
 */
@Entity
@Table(name = "RESULT_SUMMARY")
public class ResultSummary extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @Column(name = "total_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalScore = BigDecimal.ZERO;

    @Column(name = "total_coefficient", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalCoefficient = BigDecimal.ZERO;

    @Column(name = "average_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal averageScore = BigDecimal.ZERO;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition = 1;

    @Column(name = "grade_letter", length = 10)
    private String gradeLetter;

    @Column(name = "passed", nullable = false)
    private Integer passed = 1;

    @Column(name = "computed_at", nullable = false)
    private LocalDateTime computedAt;

    @Column(name = "computed_by", nullable = false, length = 100)
    private String computedBy;

    public ResultSummary() {}

    public ResultSummary(Exam exam, Enrollment enrollment, SchoolClass schoolClass,
                         BigDecimal totalScore, BigDecimal totalCoefficient, BigDecimal averageScore,
                         Integer rankPosition, String gradeLetter, Integer passed, String computedBy) {
        this.exam = exam;
        this.enrollment = enrollment;
        this.schoolClass = schoolClass;
        this.totalScore = totalScore;
        this.totalCoefficient = totalCoefficient;
        this.averageScore = averageScore;
        this.rankPosition = rankPosition;
        this.gradeLetter = gradeLetter;
        this.passed = passed;
        this.computedAt = LocalDateTime.now();
        this.computedBy = computedBy != null ? computedBy : "SYSTEM";
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getTotalCoefficient() {
        return totalCoefficient;
    }

    public void setTotalCoefficient(BigDecimal totalCoefficient) {
        this.totalCoefficient = totalCoefficient;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }

    public Integer getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(Integer rankPosition) {
        this.rankPosition = rankPosition;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public Integer getPassed() {
        return passed;
    }

    public void setPassed(Integer passed) {
        this.passed = passed;
    }

    public LocalDateTime getComputedAt() {
        return computedAt;
    }

    public void setComputedAt(LocalDateTime computedAt) {
        this.computedAt = computedAt;
    }

    public String getComputedBy() {
        return computedBy;
    }

    public void setComputedBy(String computedBy) {
        this.computedBy = computedBy;
    }
}
