package com.school.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExchangeRateDto {
    private Long id;
    private LocalDate rateDate;
    private BigDecimal usdToKhr;

    public ExchangeRateDto() {}

    public ExchangeRateDto(Long id, LocalDate rateDate, BigDecimal usdToKhr) {
        this.id = id;
        this.rateDate = rateDate;
        this.usdToKhr = usdToKhr;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getRateDate() {
        return rateDate;
    }

    public void setRateDate(LocalDate rateDate) {
        this.rateDate = rateDate;
    }

    public BigDecimal getUsdToKhr() {
        return usdToKhr;
    }

    public void setUsdToKhr(BigDecimal usdToKhr) {
        this.usdToKhr = usdToKhr;
    }
}
