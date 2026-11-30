package com.school.attendance.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyAttendanceDto {
    private Long classId;
    private String className;
    private LocalDate attendanceDate;
    private boolean locked;
    private String holidayWarning;
    private List<AttendanceItemDto> items = new ArrayList<>();
    private AttendanceSummary summary;

    public static class AttendanceSummary {
        private int totalStudents;
        private int presentCount;
        private int absentCount;
        private int permissionCount;
        private int lateCount;
        private double attendancePercentage;

        public AttendanceSummary() {}

        public AttendanceSummary(int totalStudents, int presentCount, int absentCount, int permissionCount, int lateCount, double attendancePercentage) {
            this.totalStudents = totalStudents;
            this.presentCount = presentCount;
            this.absentCount = absentCount;
            this.permissionCount = permissionCount;
            this.lateCount = lateCount;
            this.attendancePercentage = attendancePercentage;
        }

        public int getTotalStudents() {
            return totalStudents;
        }

        public void setTotalStudents(int totalStudents) {
            this.totalStudents = totalStudents;
        }

        public int getPresentCount() {
            return presentCount;
        }

        public void setPresentCount(int presentCount) {
            this.presentCount = presentCount;
        }

        public int getAbsentCount() {
            return absentCount;
        }

        public void setAbsentCount(int absentCount) {
            this.absentCount = absentCount;
        }

        public int getPermissionCount() {
            return permissionCount;
        }

        public void setPermissionCount(int permissionCount) {
            this.permissionCount = permissionCount;
        }

        public int getLateCount() {
            return lateCount;
        }

        public void setLateCount(int lateCount) {
            this.lateCount = lateCount;
        }

        public double getAttendancePercentage() {
            return attendancePercentage;
        }

        public void setAttendancePercentage(double attendancePercentage) {
            this.attendancePercentage = attendancePercentage;
        }
    }

    public DailyAttendanceDto() {}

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

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getHolidayWarning() {
        return holidayWarning;
    }

    public void setHolidayWarning(String holidayWarning) {
        this.holidayWarning = holidayWarning;
    }

    public List<AttendanceItemDto> getItems() {
        return items;
    }

    public void setItems(List<AttendanceItemDto> items) {
        this.items = items;
    }

    public AttendanceSummary getSummary() {
        return summary;
    }

    public void setSummary(AttendanceSummary summary) {
        this.summary = summary;
    }
}
