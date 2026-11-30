package com.school.score.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SaveScoresRequest {

    @NotNull(message = "សូមជ្រើសរើសការប្រឡង")
    private Long examId;

    @NotNull(message = "សូមជ្រើសរើសថ្នាក់រៀន")
    private Long classId;

    @NotNull(message = "សូមជ្រើសរើសមុខវិជ្ជា")
    private Long subjectId;

    private List<ScoreInputItem> items = new ArrayList<>();

    public SaveScoresRequest() {}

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

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public List<ScoreInputItem> getItems() {
        return items;
    }

    public void setItems(List<ScoreInputItem> items) {
        this.items = items;
    }

    public static class ScoreInputItem {
        private Long enrollmentId;
        private BigDecimal scoreValue;
        private String notes;

        public ScoreInputItem() {}

        public Long getEnrollmentId() {
            return enrollmentId;
        }

        public void setEnrollmentId(Long enrollmentId) {
            this.enrollmentId = enrollmentId;
        }

        public BigDecimal getScoreValue() {
            return scoreValue;
        }

        public void setScoreValue(BigDecimal scoreValue) {
            this.scoreValue = scoreValue;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}
