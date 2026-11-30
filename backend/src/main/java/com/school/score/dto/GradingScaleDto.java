package com.school.score.dto;

import java.math.BigDecimal;

public class GradingScaleDto {
    private Long id;
    private BigDecimal minScore;
    private BigDecimal maxScore;
    private String gradeLetter;
    private String descriptionKm;
    private BigDecimal gpaValue;
    private Integer sortOrder;

    public GradingScaleDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
