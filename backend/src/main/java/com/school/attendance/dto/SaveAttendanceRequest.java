package com.school.attendance.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SaveAttendanceRequest {

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទវត្តមាន")
    private LocalDate attendanceDate;

    private List<Item> items = new ArrayList<>();

    public static class Item {
        @NotNull(message = "សូមបញ្ជាក់លេខសម្គាល់ការចុះឈ្មោះ (Enrollment ID)")
        private Long enrollmentId;

        @NotNull(message = "សូមជ្រើសរើសស្ថានភាពវត្តមាន (PRESENT, ABSENT, PERMISSION, LATE)")
        private String status;

        private String note;

        public Item() {}

        public Item(Long enrollmentId, String status, String note) {
            this.enrollmentId = enrollmentId;
            this.status = status;
            this.note = note;
        }

        public Long getEnrollmentId() {
            return enrollmentId;
        }

        public void setEnrollmentId(Long enrollmentId) {
            this.enrollmentId = enrollmentId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }

    public SaveAttendanceRequest() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }
}
