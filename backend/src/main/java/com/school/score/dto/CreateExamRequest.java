package com.school.score.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateExamRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះការប្រឡង")
    private String name;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទការប្រឡង")
    private String examType; // MONTHLY, TERM, FINAL

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សា")
    private Long academicYearId;

    private Long termId;
    private Integer examMonth;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;

    public CreateExamRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public Long getTermId() {
        return termId;
    }

    public void setTermId(Long termId) {
        this.termId = termId;
    }

    public Integer getExamMonth() {
        return examMonth;
    }

    public void setExamMonth(Integer examMonth) {
        this.examMonth = examMonth;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
