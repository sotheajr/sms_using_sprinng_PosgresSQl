package com.school.lab.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateLabUsageLogRequest {

    private Long bookingId;

    @NotNull(message = "សូមជ្រើសរើសបន្ទប់កុំព្យូទ័រ")
    private Long roomId;

    private Long computerId;
    private String userName;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private String activityNote;

    public CreateLabUsageLogRequest() {
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getComputerId() {
        return computerId;
    }

    public void setComputerId(Long computerId) {
        this.computerId = computerId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public String getActivityNote() {
        return activityNote;
    }

    public void setActivityNote(String activityNote) {
        this.activityNote = activityNote;
    }
}
