package com.school.developer;

import java.time.LocalDateTime;

public class SupportCardDto {

    private String supportName;
    private String supportPhone;
    private String supportTelegram;
    private LocalDateTime updatedAt;

    public SupportCardDto() {}

    public SupportCardDto(String supportName, String supportPhone, String supportTelegram, LocalDateTime updatedAt) {
        this.supportName = supportName;
        this.supportPhone = supportPhone;
        this.supportTelegram = supportTelegram;
        this.updatedAt = updatedAt;
    }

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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
