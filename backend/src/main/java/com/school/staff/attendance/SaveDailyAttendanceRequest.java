package com.school.staff.attendance;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class SaveDailyAttendanceRequest {

    @NotNull(message = "សាខាមិនអាចទទេបានទេ")
    private Long branchId;

    @NotNull(message = "កាលបរិច្ឆេទមិនអាចទទេបានទេ")
    private LocalDate attendanceDate;

    private List<StaffAttendanceRecordItem> records;

    public SaveDailyAttendanceRequest() {}

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public List<StaffAttendanceRecordItem> getRecords() {
        return records;
    }

    public void setRecords(List<StaffAttendanceRecordItem> records) {
        this.records = records;
    }
}
