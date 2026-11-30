package com.school.inventory.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateItemCategoryRequest {
    @NotBlank(message = "សូមបញ្ចូលកូដប្រភេទសម្ភារៈ")
    private String code;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះប្រភេទសម្ភារៈជាភាសាខ្មែរ")
    private String nameKm;

    private String nameEn;
    private String description;
    private Integer isActive = 1;

    public CreateItemCategoryRequest() {}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKm() {
        return nameKm;
    }

    public void setNameKm(String nameKm) {
        this.nameKm = nameKm;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
