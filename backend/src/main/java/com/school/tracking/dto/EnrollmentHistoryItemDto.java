package com.school.tracking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ធាតុប្រវត្តិការចុះឈ្មោះ និងលទ្ធផលសិក្សាក្នុងសៀវភៅសិក្ខាគារិក
 */
public class EnrollmentHistoryItemDto {
    private Long enrollmentId;
    private Long academicYearId;
    private String academicYearName;
    private Long gradeId;
    private String gradeName;
    private Long classId;
    private String className;
    private String status;
    private LocalDate enrolledDate;
    private String homeroomTeacherName;

    // លទ្ធផលសិក្សាប្រចាំឆ្នាំ
    private BigDecimal yearlyTotal;
    private BigDecimal yearlyAverage;
    private Integer yearlyRank;
    private String yearlyGradeLetter;
    private Boolean passed;

    public EnrollmentHistoryItemDto() {}

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getEnrolledDate() {
        return enrolledDate;
    }

    public void setEnrolledDate(LocalDate enrolledDate) {
        this.enrolledDate = enrolledDate;
    }

    public String getHomeroomTeacherName() {
        return homeroomTeacherName;
    }

    public void setHomeroomTeacherName(String homeroomTeacherName) {
        this.homeroomTeacherName = homeroomTeacherName;
    }

    public BigDecimal getYearlyTotal() {
        return yearlyTotal;
    }

    public void setYearlyTotal(BigDecimal yearlyTotal) {
        this.yearlyTotal = yearlyTotal;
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

    public String getYearlyGradeLetter() {
        return yearlyGradeLetter;
    }

    public void setYearlyGradeLetter(String yearlyGradeLetter) {
        this.yearlyGradeLetter = yearlyGradeLetter;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }
}
