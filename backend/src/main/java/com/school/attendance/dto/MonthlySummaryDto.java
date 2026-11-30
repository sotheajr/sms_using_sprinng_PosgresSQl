package com.school.attendance.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MonthlySummaryDto {
    private Long classId;
    private String className;
    private String academicYearName;
    private int year;
    private int month;
    private int totalDaysInMonth;
    private int recordedSchoolDays;
    private List<StudentMonthlySummaryDto> students = new ArrayList<>();

    public static class StudentMonthlySummaryDto {
        private Long enrollmentId;
        private Long studentId;
        private String studentCode;
        private String studentNameKm;
        private String studentNameEn;
        private String gender;
        private int presentCount;
        private int absentCount;
        private int permissionCount;
        private int lateCount;
        private int totalDays;
        private double attendancePercentage;
        private Map<Integer, String> dailyStatusMap = new HashMap<>(); // Day of month (1..31) -> status (PRESENT, etc.)

        public StudentMonthlySummaryDto() {}

        public Long getEnrollmentId() {
            return enrollmentId;
        }

        public void setEnrollmentId(Long enrollmentId) {
            this.enrollmentId = enrollmentId;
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

        public String getStudentNameEn() {
            return studentNameEn;
        }

        public void setStudentNameEn(String studentNameEn) {
            this.studentNameEn = studentNameEn;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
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

        public int getTotalDays() {
            return totalDays;
        }

        public void setTotalDays(int totalDays) {
            this.totalDays = totalDays;
        }

        public double getAttendancePercentage() {
            return attendancePercentage;
        }

        public void setAttendancePercentage(double attendancePercentage) {
            this.attendancePercentage = attendancePercentage;
        }

        public Map<Integer, String> getDailyStatusMap() {
            return dailyStatusMap;
        }

        public void setDailyStatusMap(Map<Integer, String> dailyStatusMap) {
            this.dailyStatusMap = dailyStatusMap;
        }
    }

    public MonthlySummaryDto() {}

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

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getTotalDaysInMonth() {
        return totalDaysInMonth;
    }

    public void setTotalDaysInMonth(int totalDaysInMonth) {
        this.totalDaysInMonth = totalDaysInMonth;
    }

    public int getRecordedSchoolDays() {
        return recordedSchoolDays;
    }

    public void setRecordedSchoolDays(int recordedSchoolDays) {
        this.recordedSchoolDays = recordedSchoolDays;
    }

    public List<StudentMonthlySummaryDto> getStudents() {
        return students;
    }

    public void setStudents(List<StudentMonthlySummaryDto> students) {
        this.students = students;
    }
}
