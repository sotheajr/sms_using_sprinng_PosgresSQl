package com.school.score.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScoreGridDto {
    private Long examId;
    private String examName;
    private Long classId;
    private String className;
    private Long subjectId;
    private String subjectNameKm;
    private String subjectCode;
    private BigDecimal maxScore;
    private BigDecimal coefficient;
    private boolean isLocked;
    private String lockedBy;
    private LocalDateTime lockedAt;
    private List<ScoreEntryItemDto> students = new ArrayList<>();

    public ScoreGridDto() {}

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectNameKm() {
        return subjectNameKm;
    }

    public void setSubjectNameKm(String subjectNameKm) {
        this.subjectNameKm = subjectNameKm;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(BigDecimal coefficient) {
        this.coefficient = coefficient;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("isLocked")
    public boolean isLocked() {
        return isLocked;
    }

    public boolean getLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public String getLockedBy() {
        return lockedBy;
    }

    public void setLockedBy(String lockedBy) {
        this.lockedBy = lockedBy;
    }

    public LocalDateTime getLockedAt() {
        return lockedAt;
    }

    public void setLockedAt(LocalDateTime lockedAt) {
        this.lockedAt = lockedAt;
    }

    public List<ScoreEntryItemDto> getStudents() {
        return students;
    }

    public void setStudents(List<ScoreEntryItemDto> students) {
        this.students = students;
    }
}
