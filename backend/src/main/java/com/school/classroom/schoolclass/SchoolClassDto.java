package com.school.classroom.schoolclass;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានសង្ខេបនៃថ្នាក់រៀន
 */
public class SchoolClassDto {

    private Long id;
    private String name;
    private Long gradeId;
    private String gradeName;
    private Long academicYearId;
    private String academicYearName;
    private Long branchId;
    private String branchName;
    private Long roomId;
    private String roomName;
    private Long homeroomTeacherId;
    private String homeroomTeacherName;
    private Integer capacity;
    private String shift;
    private Integer subjectCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SchoolClassDto() {}

    public static SchoolClassDto fromEntity(SchoolClass c, int subjectCount) {
        SchoolClassDto dto = new SchoolClassDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        if (c.getGrade() != null) {
            dto.setGradeId(c.getGrade().getId());
            dto.setGradeName(c.getGrade().getNameKm());
        }
        if (c.getAcademicYear() != null) {
            dto.setAcademicYearId(c.getAcademicYear().getId());
            dto.setAcademicYearName(c.getAcademicYear().getName());
        }
        dto.setBranchId(c.getBranchId());
        if (c.getRoom() != null) {
            dto.setRoomId(c.getRoom().getId());
            dto.setRoomName(c.getRoom().getName());
        }
        if (c.getHomeroomTeacher() != null) {
            dto.setHomeroomTeacherId(c.getHomeroomTeacher().getId());
            dto.setHomeroomTeacherName(c.getHomeroomTeacher().getNameKm());
        }
        dto.setCapacity(c.getCapacity());
        dto.setShift(c.getShift());
        dto.setSubjectCount(subjectCount);
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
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

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public Long getHomeroomTeacherId() {
        return homeroomTeacherId;
    }

    public void setHomeroomTeacherId(Long homeroomTeacherId) {
        this.homeroomTeacherId = homeroomTeacherId;
    }

    public String getHomeroomTeacherName() {
        return homeroomTeacherName;
    }

    public void setHomeroomTeacherName(String homeroomTeacherName) {
        this.homeroomTeacherName = homeroomTeacherName;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public Integer getSubjectCount() {
        return subjectCount;
    }

    public void setSubjectCount(Integer subjectCount) {
        this.subjectCount = subjectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
