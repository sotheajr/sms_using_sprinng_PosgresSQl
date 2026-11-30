package com.school.timetable.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO សម្រាប់ស្នើសុំបង្កើតធាតុក្រឡាកាលវិភាគថ្មី
 */
public class CreateTimetableEntryRequest {

    @NotNull(message = "លេខសម្គាល់ថ្នាក់រៀនមិនអាចទទេបានឡើយ")
    private Long classId;

    @NotBlank(message = "ថ្ងៃនៃសប្តាហ៍មិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY|SUNDAY)$",
            message = "ថ្ងៃនៃសប្តាហ៍ត្រូវតែជា MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY ឬ SUNDAY")
    private String dayOfWeek;

    @NotNull(message = "លេខសម្គាល់ម៉ោងសិក្សាមិនអាចទទេបានឡើយ")
    private Long timeSlotId;

    @NotNull(message = "លេខសម្គាល់មុខវិជ្ជាមិនអាចទទេបានឡើយ")
    private Long subjectId;

    @NotNull(message = "លេខសម្គាល់គ្រូបង្រៀនមិនអាចទទេបានឡើយ")
    private Long teacherId;

    private Long roomId;

    private Long branchId;

    public CreateTimetableEntryRequest() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Long getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(Long timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
