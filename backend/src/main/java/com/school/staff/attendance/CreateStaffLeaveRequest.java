package com.school.staff.attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateStaffLeaveRequest {

    @NotNull(message = "លេខសម្គាល់បុគ្គលិកមិនអាចទទេបានទេ")
    private Long staffId;

    @NotBlank(message = "ប្រភេទច្បាប់មិនអាចទទេបានទេ")
    private String leaveType; // SICK, ANNUAL, PERSONAL, OTHER

    @NotNull(message = "ថ្ងៃចាប់ផ្តើមមិនអាចទទេបានទេ")
    private LocalDate startDate;

    @NotNull(message = "ថ្ងៃបញ្ចប់មិនអាចទទេបានទេ")
    private LocalDate endDate;

    private String reason;

    private Long branchId;

    public CreateStaffLeaveRequest() {}

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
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

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
