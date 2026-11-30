package com.school.classroom.schoolclass;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញមុខវិជ្ជា និងគ្រូបង្រៀនដែលបានចាត់ចែងក្នុងថ្នាក់
 */
public class ClassSubjectTeacherDto {

    private Long id;
    private Long classId;
    private Long subjectId;
    private String subjectCode;
    private String subjectNameKm;
    private String subjectNameEn;
    private BigDecimal coefficient;
    private BigDecimal maxScore;
    private Long teacherId;
    private String teacherCode;
    private String teacherNameKm;
    private BigDecimal hoursPerWeek;
    private LocalDateTime createdAt;

    public ClassSubjectTeacherDto() {}

    public static ClassSubjectTeacherDto fromEntity(ClassSubjectTeacher cst) {
        ClassSubjectTeacherDto dto = new ClassSubjectTeacherDto();
        dto.setId(cst.getId());
        if (cst.getSchoolClass() != null) {
            dto.setClassId(cst.getSchoolClass().getId());
        }
        if (cst.getSubject() != null) {
            dto.setSubjectId(cst.getSubject().getId());
            dto.setSubjectCode(cst.getSubject().getCode());
            dto.setSubjectNameKm(cst.getSubject().getNameKm());
            dto.setSubjectNameEn(cst.getSubject().getNameEn());
            dto.setCoefficient(cst.getSubject().getCoefficient());
            dto.setMaxScore(cst.getSubject().getMaxScore());
        }
        if (cst.getTeacher() != null) {
            dto.setTeacherId(cst.getTeacher().getId());
            dto.setTeacherCode(cst.getTeacher().getCode());
            dto.setTeacherNameKm(cst.getTeacher().getNameKm());
        }
        dto.setHoursPerWeek(cst.getHoursPerWeek());
        dto.setCreatedAt(cst.getCreatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectNameKm() {
        return subjectNameKm;
    }

    public void setSubjectNameKm(String nameKm) {
        this.subjectNameKm = nameKm;
    }

    public String getSubjectNameEn() {
        return subjectNameEn;
    }

    public void setSubjectNameEn(String nameEn) {
        this.subjectNameEn = nameEn;
    }

    public BigDecimal getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(BigDecimal coefficient) {
        this.coefficient = coefficient;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherCode() {
        return teacherCode;
    }

    public void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }

    public String getTeacherNameKm() {
        return teacherNameKm;
    }

    public void setTeacherNameKm(String teacherNameKm) {
        this.teacherNameKm = teacherNameKm;
    }

    public BigDecimal getHoursPerWeek() {
        return hoursPerWeek;
    }

    public void setHoursPerWeek(BigDecimal hoursPerWeek) {
        this.hoursPerWeek = hoursPerWeek;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
