package com.school.library.dto;

import jakarta.validation.constraints.NotNull;

public class BorrowBookRequest {

    @NotNull(message = "សូមជ្រើសរើសសៀវភៅដែលត្រូវខ្ចី")
    private Long bookId;

    @NotNull(message = "សូមជ្រើសរើសសមាជិកបណ្ណាល័យដែលត្រូវខ្ចី")
    private Long memberId;

    private Integer durationDays = 14; // Default 14 days
    private String note;

    public BorrowBookRequest() {
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
