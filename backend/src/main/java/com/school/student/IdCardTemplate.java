package com.school.student;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * Entity តំណាងឱ្យគំរូកាតសិស្ស (ID_CARD_TEMPLATE)
 */
@Entity
@Table(name = "ID_CARD_TEMPLATE")
public class IdCardTemplate extends BaseEntity {

    @Nationalized
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Nationalized
    @Column(name = "school_name_km", nullable = false, length = 255)
    private String schoolNameKm;

    @Column(name = "school_name_en", length = 255)
    private String schoolNameEn;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "background_color", length = 50)
    private String backgroundColor = "#1e3a8a";

    @Column(name = "header_color", length = 50)
    private String headerColor = "#ffffff";

    @Nationalized
    @Column(name = "footer_text", length = 255)
    private String footerText;

    @Column(name = "is_default", nullable = false)
    private Integer isDefault = 1;

    public IdCardTemplate() {}

    public IdCardTemplate(String name, String schoolNameKm, String schoolNameEn, String logoUrl, String backgroundColor, String headerColor, String footerText, Integer isDefault) {
        this.name = name;
        this.schoolNameKm = schoolNameKm;
        this.schoolNameEn = schoolNameEn;
        this.logoUrl = logoUrl;
        this.backgroundColor = backgroundColor != null ? backgroundColor : "#1e3a8a";
        this.headerColor = headerColor != null ? headerColor : "#ffffff";
        this.footerText = footerText;
        this.isDefault = isDefault != null ? isDefault : 1;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSchoolNameKm() {
        return schoolNameKm;
    }

    public void setSchoolNameKm(String schoolNameKm) {
        this.schoolNameKm = schoolNameKm;
    }

    public String getSchoolNameEn() {
        return schoolNameEn;
    }

    public void setSchoolNameEn(String schoolNameEn) {
        this.schoolNameEn = schoolNameEn;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public String getHeaderColor() {
        return headerColor;
    }

    public void setHeaderColor(String headerColor) {
        this.headerColor = headerColor;
    }

    public String getFooterText() {
        return footerText;
    }

    public void setFooterText(String footerText) {
        this.footerText = footerText;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }
}
