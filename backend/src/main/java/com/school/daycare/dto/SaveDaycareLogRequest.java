package com.school.daycare.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class SaveDaycareLogRequest {

    @NotNull(message = "សិស្សមិនអាចទទេឡើយ")
    private Long studentId;

    @NotNull(message = "កាលបរិច្ឆេទមិនអាចទទេឡើយ")
    private LocalDate logDate;

    private String checkIn;
    private String checkOut;
    private String pickedUpBy;
    private String note;

    public SaveDaycareLogRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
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

    public String getPickedUpBy() {
        return pickedUpBy;
    }

    public void setPickedUpBy(String pickedUpBy) {
        this.pickedUpBy = pickedUpBy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
