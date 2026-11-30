package com.school.promotion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PromotionBatchDto {

    private Long id;
    private Long fromYearId;
    private String fromYearName;
    private Long toYearId;
    private String toYearName;
    private BigDecimal passMark;
    private String status; // DRAFT, APPROVED, CANCELLED
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String notes;
    private Long branchId;
    private LocalDateTime createdAt;
    private String createdBy;

    private int totalStudents;
    private int promoteCount;
    private int retainCount;
    private int graduateCount;

    private List<PromotionItemDto> items;

    public PromotionBatchDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFromYearId() {
        return fromYearId;
    }

    public void setFromYearId(Long fromYearId) {
        this.fromYearId = fromYearId;
    }

    public String getFromYearName() {
        return fromYearName;
    }

    public void setFromYearName(String fromYearName) {
        this.fromYearName = fromYearName;
    }

    public Long getToYearId() {
        return toYearId;
    }

    public void setToYearId(Long toYearId) {
        this.toYearId = toYearId;
    }

    public String getToYearName() {
        return toYearName;
    }

    public void setToYearName(String toYearName) {
        this.toYearName = toYearName;
    }

    public BigDecimal getPassMark() {
        return passMark;
    }

    public void setPassMark(BigDecimal passMark) {
        this.passMark = passMark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getPromoteCount() {
        return promoteCount;
    }

    public void setPromoteCount(int promoteCount) {
        this.promoteCount = promoteCount;
    }

    public int getRetainCount() {
        return retainCount;
    }

    public void setRetainCount(int retainCount) {
        this.retainCount = retainCount;
    }

    public int getGraduateCount() {
        return graduateCount;
    }

    public void setGraduateCount(int graduateCount) {
        this.graduateCount = graduateCount;
    }

    public List<PromotionItemDto> getItems() {
        return items;
    }

    public void setItems(List<PromotionItemDto> items) {
        this.items = items;
    }
}
