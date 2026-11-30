package com.school.score;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

/**
 * អង្គភាពតំណាងឱ្យកម្រិតពិន្ទុ និងនិទ្ទេស (GRADING_SCALE)
 */
@Entity
@Table(name = "GRADING_SCALE")
public class GradingScale extends BaseEntity {

    @Column(name = "min_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal minScore;

    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore;

    @Column(name = "grade_letter", nullable = false, length = 10)
    private String gradeLetter;

    @Nationalized
    @Column(name = "description_km", nullable = false, length = 100)
    private String descriptionKm;

    @Column(name = "gpa_value", nullable = false, precision = 3, scale = 2)
    private BigDecimal gpaValue = BigDecimal.ZERO;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 1;

    public GradingScale() {}

    public GradingScale(BigDecimal minScore, BigDecimal maxScore, String gradeLetter, String descriptionKm, BigDecimal gpaValue, Integer sortOrder) {
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.gradeLetter = gradeLetter;
        this.descriptionKm = descriptionKm;
        this.gpaValue = gpaValue;
        this.sortOrder = sortOrder;
    }

    public BigDecimal getMinScore() {
        return minScore;
    }

    public void setMinScore(BigDecimal minScore) {
        this.minScore = minScore;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public String getDescriptionKm() {
        return descriptionKm;
    }

    public void setDescriptionKm(String descriptionKm) {
        this.descriptionKm = descriptionKm;
    }

    public BigDecimal getGpaValue() {
        return gpaValue;
    }

    public void setGpaValue(BigDecimal gpaValue) {
        this.gpaValue = gpaValue;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
