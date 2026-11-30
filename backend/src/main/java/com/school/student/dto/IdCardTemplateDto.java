package com.school.student.dto;

import com.school.student.IdCardTemplate;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានគំរូកាតសិស្ស
 */
public class IdCardTemplateDto {
    private Long id;
    private String name;
    private String schoolNameKm;
    private String schoolNameEn;
    private String logoUrl;
    private String backgroundColor;
    private String headerColor;
    private String footerText;
    private Integer isDefault;

    public IdCardTemplateDto() {}

    public static IdCardTemplateDto fromEntity(IdCardTemplate t) {
        if (t == null) return null;
        IdCardTemplateDto dto = new IdCardTemplateDto();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setSchoolNameKm(t.getSchoolNameKm());
        dto.setSchoolNameEn(t.getSchoolNameEn());
        dto.setLogoUrl(t.getLogoUrl());
        dto.setBackgroundColor(t.getBackgroundColor());
        dto.setHeaderColor(t.getHeaderColor());
        dto.setFooterText(t.getFooterText());
        dto.setIsDefault(t.getIsDefault());
        return dto;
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
