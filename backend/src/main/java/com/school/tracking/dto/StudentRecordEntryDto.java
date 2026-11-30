package com.school.tracking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់កំណត់ត្រាសិស្ស (កិរិយាមារយាទ, វិន័យ, សរសើរ, ផ្ទេរ)
 */
public class StudentRecordEntryDto {
    private Long id;
    private Long studentId;
    private String entryType;
    private String entryTypeLabel;
    private LocalDate entryDate;
    private String description;
    private String recordedByName;
    private LocalDateTime createdAt;

    public StudentRecordEntryDto() {}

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

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public String getEntryTypeLabel() {
        return entryTypeLabel;
    }

    public void setEntryTypeLabel(String entryTypeLabel) {
        this.entryTypeLabel = entryTypeLabel;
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

    public String getRecordedByName() {
        return recordedByName;
    }

    public void setRecordedByName(String recordedByName) {
        this.recordedByName = recordedByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
