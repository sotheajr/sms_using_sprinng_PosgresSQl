package com.school.classroom.subject;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * សំណើកែប្រែព័ត៌មានមុខវិជ្ជា
 */
public class UpdateSubjectRequest {

    @NotBlank(message = "កូដមុខវិជ្ជាមិនអាចទទេបានឡើយ")
    @Size(max = 50, message = "កូដមុខវិជ្ជាមិនអាចលើសពី 50 តួអក្សរបានឡើយ")
    private String code;

    @NotBlank(message = "ឈ្មោះមុខវិជ្ជាជាភាសាខ្មែរមិនអាចទទេបានឡើយ")
    @Size(max = 255, message = "ឈ្មោះមុខវិជ្ជាមិនអាចលើសពី 255 តួអក្សរបានឡើយ")
    private String nameKm;

    @Size(max = 255, message = "ឈ្មោះមុខវិជ្ជាជាឡាតាំងមិនអាចលើសពី 255 តួអក្សរបានឡើយ")
    private String nameEn;

    @NotNull(message = "មេគុណមុខវិជ្ជាមិនអាចទទេបានឡើយ")
    @DecimalMin(value = "0.01", message = "មេគុណមុខវិជ្ជាត្រូវតែធំជាង 0")
    private BigDecimal coefficient;

    @NotNull(message = "ពិន្ទុអតិបរមាមិនអាចទទេបានឡើយ")
    @DecimalMin(value = "1.00", message = "ពិន្ទុអតិបរមាត្រូវតែធំជាង 0")
    private BigDecimal maxScore;

    private List<Long> gradeIds;

    private Long branchId;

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

    public List<Long> getGradeIds() {
        return gradeIds;
    }

    public void setGradeIds(List<Long> gradeIds) {
        this.gradeIds = gradeIds;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
