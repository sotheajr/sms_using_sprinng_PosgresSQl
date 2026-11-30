package com.school.staff.attendance;

/**
 * DTO តំណាងឱ្យទិន្នន័យបុគ្គលិកម្នាក់ក្នុងតារាងចុះវត្តមានប្រចាំថ្ងៃ (Daily Attendance Board)
 */
public class StaffDailyBoardItemDto {

    private Long staffId;
    private String staffCode;
    private String staffNameKm;
    private String staffNameEn;
    private String position;
    private String department;
    private String gender;
    private String phone;

    private Long attendanceId;
    private String status; // PRESENT, ABSENT, LATE, LEAVE, MISSION
    private String checkIn;
    private String checkOut;
    private String note;

    private boolean hasApprovedLeave;
    private String leaveReason;
    private boolean isHoliday;
    private String holidayTitle;
    private boolean isOlderThanThreeDays;

    public StaffDailyBoardItemDto() {}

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Long attendanceId) {
        this.attendanceId = attendanceId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isHasApprovedLeave() {
        return hasApprovedLeave;
    }

    public void setHasApprovedLeave(boolean hasApprovedLeave) {
        this.hasApprovedLeave = hasApprovedLeave;
    }

    public String getLeaveReason() {
        return leaveReason;
    }

    public void setLeaveReason(String leaveReason) {
        this.leaveReason = leaveReason;
    }

    public boolean isHoliday() {
        return isHoliday;
    }

    public void setHoliday(boolean holiday) {
        isHoliday = holiday;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public void setHolidayTitle(String holidayTitle) {
        this.holidayTitle = holidayTitle;
    }

    public boolean isOlderThanThreeDays() {
        return isOlderThanThreeDays;
    }

    public void setOlderThanThreeDays(boolean olderThanThreeDays) {
        isOlderThanThreeDays = olderThanThreeDays;
    }
}
