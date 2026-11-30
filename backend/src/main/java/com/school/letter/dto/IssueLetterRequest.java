package com.school.letter.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class IssueLetterRequest {

    @NotNull(message = "សូមជ្រើសរើសគំរូលិខិត")
    private Long templateId;

    private Long studentId;
    private Long staffId;

    // Optional manual custom variables mapping
    private Map<String, String> variables;

    public IssueLetterRequest() {
    }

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

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public Map<String, String> getVariables() {
        return variables;
    }

    public void setVariables(Map<String, String> variables) {
        this.variables = variables;
    }
}
