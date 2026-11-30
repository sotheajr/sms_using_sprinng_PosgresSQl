package com.school.finance;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យអត្រាប្តូរប្រាក់ (EXCHANGE_RATE)
 */
@Entity
@Table(name = "EXCHANGE_RATE")
public class ExchangeRate extends BaseEntity {

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    @Column(name = "usd_to_khr", precision = 10, scale = 2, nullable = false)
    private BigDecimal usdToKhr;

    public ExchangeRate() {}

    public ExchangeRate(LocalDate rateDate, BigDecimal usdToKhr) {
        this.rateDate = rateDate;
        this.usdToKhr = usdToKhr;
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
