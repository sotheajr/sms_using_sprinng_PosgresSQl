package com.school.score.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UnlockScoreRequest {

    @NotNull(message = "សូមជ្រើសរើសការប្រឡង")
    private Long examId;

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    @NotBlank(message = "សូមបញ្ចូលមូលហេតុនៃការដោះសោពិន្ទុ")
    private String reason;

    public UnlockScoreRequest() {}

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
