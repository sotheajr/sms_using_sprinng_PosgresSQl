package com.school.tracking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * សំណើសុំចេញប័ណ្ណសរសើរជាក្រុម (Batch Issue Certificates)
 * ជាពិសេសសម្រាប់សិស្សក្នុងតារាងកិត្តិយស (Honor Roll)
 */
public class BatchIssueCertificateRequest {

    @NotNull(message = "សូមជ្រើសរើសគំរូប័ណ្ណសរសើរ (Template ID)")
    private Long templateId;

    private Long examId;

    private Long academicYearId;

    private String reason; // ឧ. "ទទួលបានចំណាត់ថ្នាក់លេខ {rank}" ឬមូលហេតុជាក់លាក់

    private LocalDate issuedDate;

    @NotEmpty(message = "សូមជ្រើសរើសសិស្សយ៉ាងហោចណាស់ម្នាក់")
    private List<Long> studentIds;

    public BatchIssueCertificateRequest() {}

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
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

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }
}
