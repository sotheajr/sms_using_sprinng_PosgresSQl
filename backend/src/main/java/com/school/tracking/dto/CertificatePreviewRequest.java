package com.school.tracking.dto;

/**
 * សំណើសុំមើលគំរូប័ណ្ណសរសើរផ្ទាល់ (Live Preview Request)
 */
public class CertificatePreviewRequest {
    private Long templateId;
    private Long studentId;
    private Long examId;
    private String customTitle;
    private String customText;
    private String reason;
    private Integer includeStamp = 1;
    private Integer includeSignature = 1;

    public CertificatePreviewRequest() {}

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getCustomTitle() {
        return customTitle;
    }

    public void setCustomTitle(String customTitle) {
        this.customTitle = customTitle;
    }

    public String getCustomText() {
        return customText;
    }

    public void setCustomText(String customText) {
        this.customText = customText;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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
}
