package com.school.tracking.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * សំណើសុំបង្កើត/កែប្រែគំរូប័ណ្ណសរសើរ
 */
public class CreateCertificateTemplateRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះគំរូប័ណ្ណសរសើរ")
    private String name;

    @NotBlank(message = "សូមបញ្ចូលចំណងជើងជាភាសាខ្មែរ (ឧ. ប័ណ្ណសរសើរ, លិខិតសរសើរ)")
    private String titleKm;

    private String backgroundImage;

    private String layoutJson;

    @NotBlank(message = "សូមបញ្ចូលអត្ថបទគំរូនៃប័ណ្ណសរសើរ")
    private String textKm;

    private Integer includeStamp = 1;

    private Integer includeSignature = 1;

    private Integer isActive = 1;

    public CreateCertificateTemplateRequest() {}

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
