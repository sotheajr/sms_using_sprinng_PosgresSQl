package com.school.tracking;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យគំរូប័ណ្ណសរសើរ (CERTIFICATE_TEMPLATE)
 */
@Entity
@Table(name = "CERTIFICATE_TEMPLATE")
public class CertificateTemplate extends BaseEntity {

    @Nationalized
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Nationalized
    @Column(name = "title_km", length = 200, nullable = false)
    private String titleKm;

    @Column(name = "background_image", length = 500)
    private String backgroundImage;

    @Lob
    @Column(name = "layout_json")
    private String layoutJson;

    @Lob
    @Nationalized
    @Column(name = "text_km")
    private String textKm;

    @Column(name = "include_stamp", nullable = false)
    private Integer includeStamp = 1;

    @Column(name = "include_signature", nullable = false)
    private Integer includeSignature = 1;

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public CertificateTemplate() {}

    public CertificateTemplate(String name, String titleKm, String textKm) {
        this.name = name;
        this.titleKm = titleKm;
        this.textKm = textKm;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitleKm() {
        return titleKm;
    }

    public void setTitleKm(String titleKm) {
        this.titleKm = titleKm;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public String getLayoutJson() {
        return layoutJson;
    }

    public void setLayoutJson(String layoutJson) {
        this.layoutJson = layoutJson;
    }

    public String getTextKm() {
        return textKm;
    }

    public void setTextKm(String textKm) {
        this.textKm = textKm;
    }

    public Integer getIncludeStamp() {
        return includeStamp;
    }

    public void setIncludeStamp(Integer includeStamp) {
        this.includeStamp = includeStamp;
    }

    public Integer getIncludeSignature() {
        return includeSignature;
    }

    public void setIncludeSignature(Integer includeSignature) {
        this.includeSignature = includeSignature;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
