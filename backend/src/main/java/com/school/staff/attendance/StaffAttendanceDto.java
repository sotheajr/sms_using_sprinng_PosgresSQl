package com.school.staff.attendance;

import java.time.LocalDate;

public class StaffAttendanceDto {

    private Long id;
    private Long staffId;
    private String staffCode;
    private String staffNameKm;
    private String staffNameEn;
    private LocalDate attendanceDate;
    private String status;
    private String checkIn;
    private String checkOut;
    private String note;
    private String recordedBy;
    private Long branchId;

    public StaffAttendanceDto() {}

    public static StaffAttendanceDto fromEntity(StaffAttendance att) {
        if (att == null) return null;
        StaffAttendanceDto dto = new StaffAttendanceDto();
        dto.setId(att.getId());
        if (att.getStaff() != null) {
            dto.setStaffId(att.getStaff().getId());
            dto.setStaffCode(att.getStaff().getCode());
            dto.setStaffNameKm(att.getStaff().getNameKm());
            dto.setStaffNameEn(att.getStaff().getNameEn());
        }
        dto.setAttendanceDate(att.getAttendanceDate());
        dto.setStatus(att.getStatus());
        dto.setCheckIn(att.getCheckIn());
        dto.setCheckOut(att.getCheckOut());
        dto.setNote(att.getNote());
        dto.setRecordedBy(att.getRecordedBy());
        dto.setBranchId(att.getBranchId());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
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

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
