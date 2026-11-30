package com.school.student.dto;

import com.school.student.Enrollment;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានការចុះឈ្មោះចូលរៀន
 */
public class EnrollmentDto {
    private Long id;
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private Long classId;
    private String className;
    private Long gradeId;
    private String gradeNameKm;
    private Long academicYearId;
    private String academicYearName;
    private LocalDate enrolledDate;
    private String status;
    private String notes;
    private LocalDateTime createdAt;

    public EnrollmentDto() {}

    public static EnrollmentDto fromEntity(Enrollment e) {
        if (e == null) return null;
        EnrollmentDto dto = new EnrollmentDto();
        dto.setId(e.getId());
        if (e.getStudent() != null) {
            dto.setStudentId(e.getStudent().getId());
            dto.setStudentCode(e.getStudent().getCode());
            dto.setStudentNameKm(e.getStudent().getNameKm());
        }
        if (e.getSchoolClass() != null) {
            dto.setClassId(e.getSchoolClass().getId());
            dto.setClassName(e.getSchoolClass().getName());
            if (e.getSchoolClass().getGrade() != null) {
                dto.setGradeId(e.getSchoolClass().getGrade().getId());
                dto.setGradeNameKm(e.getSchoolClass().getGrade().getNameKm());
            }
        }
        if (e.getAcademicYear() != null) {
            dto.setAcademicYearId(e.getAcademicYear().getId());
            dto.setAcademicYearName(e.getAcademicYear().getName());
        }
        dto.setEnrolledDate(e.getEnrolledDate());
        dto.setStatus(e.getStatus());
        dto.setNotes(e.getNotes());
        dto.setCreatedAt(e.getCreatedAt());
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

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getGradeNameKm() {
        return gradeNameKm;
    }

    public void setGradeNameKm(String gradeNameKm) {
        this.gradeNameKm = gradeNameKm;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public LocalDate getEnrolledDate() {
        return enrolledDate;
    }

    public void setEnrolledDate(LocalDate enrolledDate) {
        this.enrolledDate = enrolledDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
