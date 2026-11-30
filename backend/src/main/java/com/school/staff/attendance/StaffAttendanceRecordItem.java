package com.school.staff.attendance;

import jakarta.validation.constraints.NotNull;

public class StaffAttendanceRecordItem {

    @NotNull(message = "លេខសម្គាល់បុគ្គលិកមិនអាចទទេបានទេ")
    private Long staffId;

    @NotNull(message = "ស្ថានភាពវត្តមានមិនអាចទទេបានទេ")
    private String status; // PRESENT, ABSENT, LATE, LEAVE, MISSION

    private String checkIn;
    private String checkOut;
    private String note;

    public StaffAttendanceRecordItem() {}

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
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
}
