package com.school.dashboard;

public class TeacherTimetableSlotDto {

    private Integer periodNumber;
    private String startTime;
    private String endTime;
    private String subjectName;
    private String className;
    private String roomName;

    public TeacherTimetableSlotDto() {}

    public TeacherTimetableSlotDto(Integer periodNumber, String startTime, String endTime, String subjectName, String className, String roomName) {
        this.periodNumber = periodNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.subjectName = subjectName;
        this.className = className;
        this.roomName = roomName;
    }

    public Integer getPeriodNumber() {
        return periodNumber;
    }

    public void setPeriodNumber(Integer periodNumber) {
        this.periodNumber = periodNumber;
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

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
}
