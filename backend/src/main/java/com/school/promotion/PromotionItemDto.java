package com.school.promotion;

import java.math.BigDecimal;

public class PromotionItemDto {

    private Long id;
    private Long batchId;
    private Long enrollmentId;
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String gender;
    private Long fromClassId;
    private String fromClassName;
    private BigDecimal yearlyAverage;
    private Integer yearlyRank;
    private String decision; // PROMOTE, RETAIN, GRADUATE
    private Long targetClassId;
    private String targetClassName;
    private String notes;

    public PromotionItemDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentNameKm() {
        return studentNameKm;
    }

    public void setStudentNameKm(String studentNameKm) {
        this.studentNameKm = studentNameKm;
    }

    public String getStudentNameEn() {
        return studentNameEn;
    }

    public void setStudentNameEn(String studentNameEn) {
        this.studentNameEn = studentNameEn;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Long getFromClassId() {
        return fromClassId;
    }

    public void setFromClassId(Long fromClassId) {
        this.fromClassId = fromClassId;
    }

    public String getFromClassName() {
        return fromClassName;
    }

    public void setFromClassName(String fromClassName) {
        this.fromClassName = fromClassName;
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

    public Long getTargetClassId() {
        return targetClassId;
    }

    public void setTargetClassId(Long targetClassId) {
        this.targetClassId = targetClassId;
    }

    public String getTargetClassName() {
        return targetClassName;
    }

    public void setTargetClassName(String targetClassName) {
        this.targetClassName = targetClassName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
