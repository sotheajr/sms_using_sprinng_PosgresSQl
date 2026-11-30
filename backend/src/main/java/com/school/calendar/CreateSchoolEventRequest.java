package com.school.calendar;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateSchoolEventRequest {

    @NotBlank(message = "សូមបញ្ចូលចំណងជើងព្រឹត្តិការណ៍")
    private String title;

    @NotBlank(message = "សូមជ្រើសរើសប្រភេទព្រឹត្តិការណ៍")
    private String type; // HOLIDAY, EXAM, EVENT, MEETING

    @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទចាប់ផ្តើម")
    private LocalDate startDate;

    @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទបញ្ចប់")
    private LocalDate endDate;

    private Long gradeId;
    private String description;
    private String color;
    private Long branchId;

    public CreateSchoolEventRequest() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
