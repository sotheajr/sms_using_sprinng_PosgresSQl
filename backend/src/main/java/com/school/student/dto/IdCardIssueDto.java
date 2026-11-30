package com.school.student.dto;

import com.school.student.IdCardIssue;

import java.time.LocalDate;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានការចេញកាតសិស្ស
 */
public class IdCardIssueDto {
    private Long id;
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String cardNo;
    private LocalDate issuedDate;
    private LocalDate expiryDate;
    private Long templateId;
    private String templateName;

    public IdCardIssueDto() {}

    public static IdCardIssueDto fromEntity(IdCardIssue issue) {
        if (issue == null) return null;
        IdCardIssueDto dto = new IdCardIssueDto();
        dto.setId(issue.getId());
        if (issue.getStudent() != null) {
            dto.setStudentId(issue.getStudent().getId());
            dto.setStudentCode(issue.getStudent().getCode());
            dto.setStudentNameKm(issue.getStudent().getNameKm());
            dto.setStudentNameEn(issue.getStudent().getNameEn());
        }
        dto.setCardNo(issue.getCardNo());
        dto.setIssuedDate(issue.getIssuedDate());
        dto.setExpiryDate(issue.getExpiryDate());
        if (issue.getTemplate() != null) {
            dto.setTemplateId(issue.getTemplate().getId());
            dto.setTemplateName(issue.getTemplate().getName());
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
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
}
