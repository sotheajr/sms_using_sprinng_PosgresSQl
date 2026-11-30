package com.school.developer;

import java.math.BigDecimal;

public class SystemSettingsDto {

    private BigDecimal passMark;
    private String receiptPrefix;
    private BigDecimal defaultExchangeRate;
    private String supportName;
    private String supportPhone;
    private String supportTelegram;

    public SystemSettingsDto() {}

    public BigDecimal getPassMark() {
        return passMark;
    }

    public void setPassMark(BigDecimal passMark) {
        this.passMark = passMark;
    }

    public String getReceiptPrefix() {
        return receiptPrefix;
    }

    public void setReceiptPrefix(String receiptPrefix) {
        this.receiptPrefix = receiptPrefix;
    }

    public BigDecimal getDefaultExchangeRate() {
        return defaultExchangeRate;
    }

    public void setDefaultExchangeRate(BigDecimal defaultExchangeRate) {
        this.defaultExchangeRate = defaultExchangeRate;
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
}
