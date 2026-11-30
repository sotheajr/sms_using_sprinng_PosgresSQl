package com.school.dashboard;

import java.util.ArrayList;
import java.util.List;

public class TeacherDashboardDto {

    private Long teacherStaffId;
    private String teacherName;
    private long myClassesCount;
    private long myStudentsCount;
    private double myClassesTodayAttendancePercentage;

    private List<TeacherClassSummaryDto> myClasses = new ArrayList<>();
    private List<TeacherTimetableSlotDto> todayTimetable = new ArrayList<>();
    private List<DashboardEventDto> upcomingEvents = new ArrayList<>();

    public TeacherDashboardDto() {}

    public Long getTeacherStaffId() {
        return teacherStaffId;
    }

    public void setTeacherStaffId(Long teacherStaffId) {
        this.teacherStaffId = teacherStaffId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public long getMyClassesCount() {
        return myClassesCount;
    }

    public void setMyClassesCount(long myClassesCount) {
        this.myClassesCount = myClassesCount;
    }

    public long getMyStudentsCount() {
        return myStudentsCount;
    }

    public void setMyStudentsCount(long myStudentsCount) {
        this.myStudentsCount = myStudentsCount;
    }

    public double getMyClassesTodayAttendancePercentage() {
        return myClassesTodayAttendancePercentage;
    }

    public void setMyClassesTodayAttendancePercentage(double myClassesTodayAttendancePercentage) {
        this.myClassesTodayAttendancePercentage = myClassesTodayAttendancePercentage;
    }

    public List<TeacherClassSummaryDto> getMyClasses() {
        return myClasses;
    }

    public void setMyClasses(List<TeacherClassSummaryDto> myClasses) {
        this.myClasses = myClasses;
    }

    public List<TeacherTimetableSlotDto> getTodayTimetable() {
        return todayTimetable;
    }

    public void setTodayTimetable(List<TeacherTimetableSlotDto> todayTimetable) {
        this.todayTimetable = todayTimetable;
    }

    public List<DashboardEventDto> getUpcomingEvents() {
        return upcomingEvents;
    }

    public void setUpcomingEvents(List<DashboardEventDto> upcomingEvents) {
        this.upcomingEvents = upcomingEvents;
    }
}
