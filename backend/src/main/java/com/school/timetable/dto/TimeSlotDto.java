package com.school.timetable.dto;

import com.school.timetable.TimeSlot;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានម៉ោងសិក្សា (TimeSlot)
 */
public class TimeSlotDto {
    private Long id;
    private String name;
    private String startTime;
    private String endTime;
    private String shift;
    private Integer isBreak;
    private Integer sortOrder;
    private Long branchId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TimeSlotDto() {}

    public TimeSlotDto(Long id, String name, String startTime, String endTime, String shift,
                       Integer isBreak, Integer sortOrder, Long branchId,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.shift = shift;
        this.isBreak = isBreak;
        this.sortOrder = sortOrder;
        this.branchId = branchId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static TimeSlotDto fromEntity(TimeSlot entity) {
        if (entity == null) return null;
        return new TimeSlotDto(
                entity.getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getShift(),
                entity.getIsBreak(),
                entity.getSortOrder(),
                entity.getBranchId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public Integer getIsBreak() {
        return isBreak;
    }

    public void setIsBreak(Integer isBreak) {
        this.isBreak = isBreak;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
