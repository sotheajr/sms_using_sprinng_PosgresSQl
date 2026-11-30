package com.school.developer;

import jakarta.validation.constraints.NotBlank;

public class UpdateSupportCardRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះផ្នែកជំនួយ")
    private String supportName;

    @NotBlank(message = "សូមបញ្ចូលលេខទូរស័ព្ទ")
    private String supportPhone;

    private String supportTelegram;

    public UpdateSupportCardRequest() {}

    public String getSupportName() {
        return supportName;
    }

    public void setSupportName(String supportName) {
        this.supportName = supportName;
    }

    public String getSupportPhone() {
        return supportPhone;
    }

    public void setSupportPhone(String supportPhone) {
        this.supportPhone = supportPhone;
    }

    public String getSupportTelegram() {
        return supportTelegram;
    }

    public void setSupportTelegram(String supportTelegram) {
        this.supportTelegram = supportTelegram;
    }
}
