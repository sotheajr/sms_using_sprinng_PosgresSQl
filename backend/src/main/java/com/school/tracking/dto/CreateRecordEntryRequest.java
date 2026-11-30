package com.school.tracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * សំណើសុំបង្កើតកំណត់ត្រាសិស្សសម្រាប់សៀវភៅសិក្ខាគារិក
 */
public class CreateRecordEntryRequest {

    @NotNull(message = "សូមបញ្ជាក់ Student ID")
    private Long studentId;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទកំណត់ត្រា (CONDUCT, ACADEMIC, TRANSFER, AWARD, DISCIPLINE, HEALTH)")
    private String entryType;

    @NotNull(message = "សូមបញ្ជាក់កាលបរិច្ឆេទ")
    private LocalDate entryDate;

    @NotBlank(message = "សូមបញ្ចូលសេចក្តីពិពណ៌នា/កំណត់សម្គាល់")
    private String description;

    public CreateRecordEntryRequest() {}

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
