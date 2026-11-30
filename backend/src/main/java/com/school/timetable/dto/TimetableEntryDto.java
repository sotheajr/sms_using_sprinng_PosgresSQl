package com.school.timetable.dto;

import com.school.timetable.TimetableEntry;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានធាតុក្រឡាកាលវិភាគ (TimetableEntry)
 */
public class TimetableEntryDto {
    private Long id;
    private Long classId;
    private String className;
    private String dayOfWeek;
    private String dayOfWeekKm;

    private Long timeSlotId;
    private String timeSlotName;
    private String startTime;
    private String endTime;
    private String shift;
    private Integer isBreak;

    private Long subjectId;
    private String subjectCode;
    private String subjectNameKm;

    private Long teacherId;
    private String teacherCode;
    private String teacherNameKm;

    private Long roomId;
    private String roomName;

    private String warning;
    private Long branchId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TimetableEntryDto() {}

    public static String getDayKm(String day) {
        if (day == null) return "";
        return switch (day.toUpperCase()) {
            case "MONDAY" -> "ច័ន្ទ";
            case "TUESDAY" -> "អង្គារ";
            case "WEDNESDAY" -> "ពុធ";
            case "THURSDAY" -> "ព្រហស្បតិ៍";
            case "FRIDAY" -> "សុក្រ";
            case "SATURDAY" -> "សៅរ៍";
            case "SUNDAY" -> "អាទិត្យ";
            default -> day;
        };
    }

    public static TimetableEntryDto fromEntity(TimetableEntry entity) {
        return fromEntity(entity, null);
    }

    public static TimetableEntryDto fromEntity(TimetableEntry entity, String warning) {
        if (entity == null) return null;
        TimetableEntryDto dto = new TimetableEntryDto();
        dto.setId(entity.getId());
        dto.setClassId(entity.getSchoolClass() != null ? entity.getSchoolClass().getId() : null);
        dto.setClassName(entity.getSchoolClass() != null ? entity.getSchoolClass().getName() : null);
        dto.setDayOfWeek(entity.getDayOfWeek());
        dto.setDayOfWeekKm(getDayKm(entity.getDayOfWeek()));

        if (entity.getTimeSlot() != null) {
            dto.setTimeSlotId(entity.getTimeSlot().getId());
            dto.setTimeSlotName(entity.getTimeSlot().getName());
            dto.setStartTime(entity.getTimeSlot().getStartTime());
            dto.setEndTime(entity.getTimeSlot().getEndTime());
            dto.setShift(entity.getTimeSlot().getShift());
            dto.setIsBreak(entity.getTimeSlot().getIsBreak());
        }

        if (entity.getSubject() != null) {
            dto.setSubjectId(entity.getSubject().getId());
            dto.setSubjectCode(entity.getSubject().getCode());
            dto.setSubjectNameKm(entity.getSubject().getNameKm());
        }

        if (entity.getTeacher() != null) {
            dto.setTeacherId(entity.getTeacher().getId());
            dto.setTeacherCode(entity.getTeacher().getCode());
            dto.setTeacherNameKm(entity.getTeacher().getNameKm());
        }

        if (entity.getRoom() != null) {
            dto.setRoomId(entity.getRoom().getId());
            dto.setRoomName(entity.getRoom().getName());
        }

        dto.setWarning(warning);
        dto.setBranchId(entity.getBranchId());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getDayOfWeekKm() {
        return dayOfWeekKm;
    }

    public void setDayOfWeekKm(String dayOfWeekKm) {
        this.dayOfWeekKm = dayOfWeekKm;
    }

    public Long getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(Long timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public String getTimeSlotName() {
        return timeSlotName;
    }

    public void setTimeSlotName(String timeSlotName) {
        this.timeSlotName = timeSlotName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public Integer getIsBreak() {
        return isBreak;
    }

    public void setIsBreak(Integer isBreak) {
        this.isBreak = isBreak;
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

    public void setSubjectNameKm(String subjectNameKm) {
        this.subjectNameKm = subjectNameKm;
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

    public String getWarning() {
        return warning;
    }

    public void setWarning(String warning) {
        this.warning = warning;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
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
