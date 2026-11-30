package com.school.tracking.dto;

import java.time.LocalDate;

/**
 * DTO សម្រាប់ប័ណ្ណសរសើរដែលបានចេញ (Certificate Issue DTO)
 */
public class CertificateIssueDto {
    private Long id;
    private Long templateId;
    private String templateName;
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String gender;
    private String className;
    private String academicYearName;
    private Long examId;
    private String examName;
    private String reason;
    private LocalDate issuedDate;
    private String serialNo;
    private String status;

    // ទិន្នន័យសម្រាប់បង្ហាញ និងបោះពុម្ពប័ណ្ណសរសើរ
    private String titleKm;
    private String textResolved;
    private String schoolNameKm;
    private String directorName;
    private String stampImage;
    private String signatureImage;
    private Integer includeStamp = 1;
    private Integer includeSignature = 1;
    private String layoutJson;

    public CertificateIssueDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTitleKm() {
        return titleKm;
    }

    public void setTitleKm(String titleKm) {
        this.titleKm = titleKm;
    }

    public String getTextResolved() {
        return textResolved;
    }

    public void setTextResolved(String textResolved) {
        this.textResolved = textResolved;
    }

    public String getSchoolNameKm() {
        return schoolNameKm;
    }

    public void setSchoolNameKm(String schoolNameKm) {
        this.schoolNameKm = schoolNameKm;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public String getStampImage() {
        return stampImage;
    }

    public void setStampImage(String stampImage) {
        this.stampImage = stampImage;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

    public Integer getIncludeStamp() {
        return includeStamp;
    }

    public void setIncludeStamp(Integer includeStamp) {
        this.includeStamp = includeStamp;
    }

    public Integer getIncludeSignature() {
        return includeSignature;
    }

    public void setIncludeSignature(Integer includeSignature) {
        this.includeSignature = includeSignature;
    }

    public String getLayoutJson() {
        return layoutJson;
    }

    public void setLayoutJson(String layoutJson) {
        this.layoutJson = layoutJson;
    }
}
