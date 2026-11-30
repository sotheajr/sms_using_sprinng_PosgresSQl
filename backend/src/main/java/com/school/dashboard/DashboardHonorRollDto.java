package com.school.dashboard;

import java.math.BigDecimal;

public class DashboardHonorRollDto {

    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String className;
    private BigDecimal averageScore;
    private Integer rankPosition;

    public DashboardHonorRollDto() {}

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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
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
}
