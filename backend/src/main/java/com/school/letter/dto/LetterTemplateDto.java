package com.school.letter.dto;

import java.time.LocalDateTime;

public class LetterTemplateDto {
    private Long id;
    private String code;
    private String type;
    private String titleKm;
    private String bodyKm;
    private Integer isActive;
    private Long branchId;
    private LocalDateTime createdAt;

    public LetterTemplateDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitleKm() {
        return titleKm;
    }

    public void setTitleKm(String titleKm) {
        this.titleKm = titleKm;
    }

    public String getBodyKm() {
        return bodyKm;
    }

    public void setBodyKm(String bodyKm) {
        this.bodyKm = bodyKm;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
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
}
