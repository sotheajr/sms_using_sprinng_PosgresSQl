package com.school.inventory;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * ប្រភេទសម្ភារៈ/ទំនិញ (ITEM_CATEGORY)
 */
@Entity
@Table(name = "item_category")
public class ItemCategory extends BaseEntity {

    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "name_km", length = 100, nullable = false)
    private String nameKm;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Nationalized
    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public ItemCategory() {}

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
