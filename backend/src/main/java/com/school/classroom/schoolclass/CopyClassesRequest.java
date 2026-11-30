package com.school.classroom.schoolclass;

import jakarta.validation.constraints.NotNull;

/**
 * សំណើចម្លងថ្នាក់រៀនពីឆ្នាំសិក្សាមុន
 */
public class CopyClassesRequest {

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សាប្រភព")
    private Long sourceAcademicYearId;

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សាគោលដៅ")
    private Long targetAcademicYearId;

    private boolean copyRooms = false;

    private boolean copyTeachers = false;

    public Long getSourceAcademicYearId() {
        return sourceAcademicYearId;
    }

    public void setSourceAcademicYearId(Long sourceAcademicYearId) {
        this.sourceAcademicYearId = sourceAcademicYearId;
    }

    public Long getTargetAcademicYearId() {
        return targetAcademicYearId;
    }

    public void setTargetAcademicYearId(Long targetAcademicYearId) {
        this.targetAcademicYearId = targetAcademicYearId;
    }

    public boolean isCopyRooms() {
        return copyRooms;
    }

    public void setCopyRooms(boolean copyRooms) {
        this.copyRooms = copyRooms;
    }

    public boolean isCopyTeachers() {
        return copyTeachers;
    }

    public void setCopyTeachers(boolean copyTeachers) {
        this.copyTeachers = copyTeachers;
    }
}
