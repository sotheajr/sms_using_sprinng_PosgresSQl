package com.school.classroom.room;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានបន្ទប់រៀន
 */
public class RoomDto {

    private Long id;
    private String name;
    private Integer capacity;
    private String type;
    private Long branchId;
    private Integer isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RoomDto() {}

    public RoomDto(Long id, String name, Integer capacity, String type, Long branchId,
                   Integer isActive, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.type = type;
        this.branchId = branchId;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static RoomDto fromEntity(Room r) {
        return new RoomDto(
                r.getId(),
                r.getName(),
                r.getCapacity(),
                r.getType(),
                r.getBranchId(),
                r.getIsActive(),
                r.getCreatedAt(),
                r.getUpdatedAt()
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

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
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
