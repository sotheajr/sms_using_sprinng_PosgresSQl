package com.school.student.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO សម្រាប់ស្នើសុំចុះឈ្មោះសិស្សចូលរៀន
 */
public class CreateEnrollmentRequest {

    @NotNull(message = "លេខសម្គាល់សិស្សមិនអាចទទេបានឡើយ")
    private Long studentId;

    @NotNull(message = "លេខសម្គាល់ថ្នាក់រៀនមិនអាចទទេបានឡើយ")
    private Long classId;

    @NotNull(message = "លេខសម្គាល់ឆ្នាំសិក្សាមិនអាចទទេបានឡើយ")
    private Long academicYearId;

    private LocalDate enrolledDate;
    private String notes;

    public CreateEnrollmentRequest() {}

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public LocalDate getEnrolledDate() {
        return enrolledDate;
    }

    public void setEnrolledDate(LocalDate enrolledDate) {
        this.enrolledDate = enrolledDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
