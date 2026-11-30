package com.school.score.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LockScoreRequest {

    @NotNull(message = "សូមជ្រើសរើសការប្រឡង")
    private Long examId;

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    public LockScoreRequest() {}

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
}
