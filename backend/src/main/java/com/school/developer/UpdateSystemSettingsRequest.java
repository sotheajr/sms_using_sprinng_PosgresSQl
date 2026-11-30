package com.school.developer;

import java.math.BigDecimal;

public class UpdateSystemSettingsRequest {

    private BigDecimal passMark;
    private String receiptPrefix;
    private BigDecimal defaultExchangeRate;

    public UpdateSystemSettingsRequest() {}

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
}
