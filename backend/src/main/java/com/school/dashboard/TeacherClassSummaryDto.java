package com.school.dashboard;

public class TeacherClassSummaryDto {

    private Long classId;
    private String className;
    private String gradeName;
    private int studentCount;
    private String shift;
    private String roomName;
    private boolean isHomeroom;

    public TeacherClassSummaryDto() {}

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

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public boolean isHomeroom() {
        return isHomeroom;
    }

    public void setHomeroom(boolean homeroom) {
        isHomeroom = homeroom;
    }
}
