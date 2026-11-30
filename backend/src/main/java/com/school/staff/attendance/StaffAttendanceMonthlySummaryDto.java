package com.school.staff.attendance;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO តំណាងឱ្យរបាយការណ៍សង្ខេបវត្តមានប្រចាំខែរបស់បុគ្គលិក (Monthly Attendance Summary)
 */
public class StaffAttendanceMonthlySummaryDto {

    private Long staffId;
    private String staffCode;
    private String staffNameKm;
    private String staffNameEn;
    private String position;
    private String department;

    private int totalPresent;
    private int totalLate;
    private int totalAbsent;
    private int totalLeave;
    private int totalMission;
    private int totalRecordedDays;
    private double attendanceRatePercentage;

    // Daily breakdown for monthly table columns (key = "YYYY-MM-DD", value = status)
    private Map<String, String> dailyStatus = new HashMap<>();

    public StaffAttendanceMonthlySummaryDto() {}

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getStaffCode() {
        return staffCode;
    }

    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
    }

    public String getStaffNameKm() {
        return staffNameKm;
    }

    public void setStaffNameKm(String staffNameKm) {
        this.staffNameKm = staffNameKm;
    }

    public String getStaffNameEn() {
        return staffNameEn;
    }

    public void setStaffNameEn(String staffNameEn) {
        this.staffNameEn = staffNameEn;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getTotalPresent() {
        return totalPresent;
    }

    public void setTotalPresent(int totalPresent) {
        this.totalPresent = totalPresent;
    }

    public int getTotalLate() {
        return totalLate;
    }

    public void setTotalLate(int totalLate) {
        this.totalLate = totalLate;
    }

    public int getTotalAbsent() {
        return totalAbsent;
    }

    public void setTotalAbsent(int totalAbsent) {
        this.totalAbsent = totalAbsent;
    }

    public int getTotalLeave() {
        return totalLeave;
    }

    public void setTotalLeave(int totalLeave) {
        this.totalLeave = totalLeave;
    }

    public int getTotalMission() {
        return totalMission;
    }

    public void setTotalMission(int totalMission) {
        this.totalMission = totalMission;
    }

    public int getTotalRecordedDays() {
        return totalRecordedDays;
    }

    public void setTotalRecordedDays(int totalRecordedDays) {
        this.totalRecordedDays = totalRecordedDays;
    }

    public double getAttendanceRatePercentage() {
        return attendanceRatePercentage;
    }

    public void setAttendanceRatePercentage(double attendanceRatePercentage) {
        this.attendanceRatePercentage = attendanceRatePercentage;
    }

    public Map<String, String> getDailyStatus() {
        return dailyStatus;
    }

    public void setDailyStatus(Map<String, String> dailyStatus) {
        this.dailyStatus = dailyStatus;
    }
}
