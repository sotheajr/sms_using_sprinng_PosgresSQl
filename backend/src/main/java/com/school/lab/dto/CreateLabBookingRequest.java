package com.school.lab.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateLabBookingRequest {

    @NotNull(message = "សូមជ្រើសរើសបន្ទប់កុំព្យូទ័រ")
    private Long roomId;

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    @NotNull(message = "សូមជ្រើសរើសគ្រូបង្រៀន")
    private Long teacherId;

    @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទកក់")
    private LocalDate bookingDate;

    @NotNull(message = "សូមជ្រើសរើសម៉ោងសិក្សា (Time Slot)")
    private Long timeSlotId;

    private String purpose;

    public CreateLabBookingRequest() {
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public Long getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(Long timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
