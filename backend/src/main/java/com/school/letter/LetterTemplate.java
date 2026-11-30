package com.school.letter;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "letter_template")
public class LetterTemplate extends BaseEntity {

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "title_km", nullable = false, length = 255)
    private String titleKm;

    @Lob
    @Column(name = "body_km", nullable = false)
    private String bodyKm;

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public LetterTemplate() {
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
}
