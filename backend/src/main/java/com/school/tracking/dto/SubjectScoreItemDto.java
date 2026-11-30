package com.school.tracking.dto;

import java.math.BigDecimal;

/**
 * ព័ត៌មានលម្អិតពិន្ទុតាមមុខវិជ្ជាក្នុងសៀវភៅតាមដាន
 */
public class SubjectScoreItemDto {
    private Long subjectId;
    private String subjectCode;
    private String subjectNameKm;
    private BigDecimal coefficient;
    private BigDecimal maxScore;
    private BigDecimal score;
    private BigDecimal weightedScore;

    public SubjectScoreItemDto() {}

    public SubjectScoreItemDto(Long subjectId, String subjectCode, String subjectNameKm,
                               BigDecimal coefficient, BigDecimal maxScore, BigDecimal score, BigDecimal weightedScore) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectNameKm = subjectNameKm;
        this.coefficient = coefficient;
        this.maxScore = maxScore;
        this.score = score;
        this.weightedScore = weightedScore;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectNameKm() {
        return subjectNameKm;
    }

    public void setSubjectNameKm(String subjectNameKm) {
        this.subjectNameKm = subjectNameKm;
    }

    public BigDecimal getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(BigDecimal coefficient) {
        this.coefficient = coefficient;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getWeightedScore() {
        return weightedScore;
    }

    public void setWeightedScore(BigDecimal weightedScore) {
        this.weightedScore = weightedScore;
    }
}
