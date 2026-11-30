package com.school.staff.attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StaffLeaveDto {

    private Long id;
    private Long staffId;
    private String staffCode;
    private String staffNameKm;
    private String staffNameEn;
    private String position;
    private String department;

    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private String approvedBy;
    private Long branchId;
    private LocalDateTime createdAt;

    public StaffLeaveDto() {}

    public static StaffLeaveDto fromEntity(StaffLeave leave) {
        if (leave == null) return null;
        StaffLeaveDto dto = new StaffLeaveDto();
        dto.setId(leave.getId());
        if (leave.getStaff() != null) {
            dto.setStaffId(leave.getStaff().getId());
            dto.setStaffCode(leave.getStaff().getCode());
            dto.setStaffNameKm(leave.getStaff().getNameKm());
            dto.setStaffNameEn(leave.getStaff().getNameEn());
            dto.setPosition(leave.getStaff().getPosition());
            dto.setDepartment(leave.getStaff().getDepartment());
        }
        dto.setLeaveType(leave.getLeaveType());
        dto.setStartDate(leave.getStartDate());
        dto.setEndDate(leave.getEndDate());
        dto.setReason(leave.getReason());
        dto.setStatus(leave.getStatus());
        dto.setApprovedBy(leave.getApprovedBy());
        dto.setBranchId(leave.getBranchId());
        dto.setCreatedAt(leave.getCreatedAt());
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

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
