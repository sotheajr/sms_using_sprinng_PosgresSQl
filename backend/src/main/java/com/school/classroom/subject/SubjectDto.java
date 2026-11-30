package com.school.classroom.subject;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានមុខវិជ្ជា
 */
public class SubjectDto {

    private Long id;
    private String code;
    private String nameKm;
    private String nameEn;
    private BigDecimal coefficient;
    private BigDecimal maxScore;
    private Long branchId;
    private List<Long> gradeIds;
    private List<String> gradeNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SubjectDto() {}

    public SubjectDto(Long id, String code, String nameKm, String nameEn, BigDecimal coefficient,
                      BigDecimal maxScore, Long branchId, List<Long> gradeIds, List<String> gradeNames,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.nameKm = nameKm;
        this.nameEn = nameEn;
        this.coefficient = coefficient;
        this.maxScore = maxScore;
        this.branchId = branchId;
        this.gradeIds = gradeIds;
        this.gradeNames = gradeNames;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static SubjectDto fromEntity(Subject s, List<Long> gradeIds, List<String> gradeNames) {
        return new SubjectDto(
                s.getId(),
                s.getCode(),
                s.getNameKm(),
                s.getNameEn(),
                s.getCoefficient(),
                s.getMaxScore(),
                s.getBranchId(),
                gradeIds,
                gradeNames,
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKm() {
        return nameKm;
    }

    public void setNameKm(String nameKm) {
        this.nameKm = nameKm;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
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

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public List<Long> getGradeIds() {
        return gradeIds;
    }

    public void setGradeIds(List<Long> gradeIds) {
        this.gradeIds = gradeIds;
    }

    public List<String> getGradeNames() {
        return gradeNames;
    }

    public void setGradeNames(List<String> gradeNames) {
        this.gradeNames = gradeNames;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
