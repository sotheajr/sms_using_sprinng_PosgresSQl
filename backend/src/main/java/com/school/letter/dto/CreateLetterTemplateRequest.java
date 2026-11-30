package com.school.letter.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateLetterTemplateRequest {

    @NotBlank(message = "កូដគំរូលិខិតមិនអាចទទេបានទេ")
    private String code;

    @NotBlank(message = "ប្រភេទលិខិតមិនអាចទទេបានទេ")
    private String type;

    @NotBlank(message = "ចំណងជើងលិខិតមិនអាចទទេបានទេ")
    private String titleKm;

    @NotBlank(message = "ខ្លឹមសារលិខិតមិនអាចទទេបានទេ")
    private String bodyKm;

    public CreateLetterTemplateRequest() {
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
}
