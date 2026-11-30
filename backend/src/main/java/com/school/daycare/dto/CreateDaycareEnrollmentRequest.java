package com.school.daycare.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateDaycareEnrollmentRequest {

    @NotNull(message = "សិស្សមិនអាចទទេឡើយ")
    private Long studentId;

    @NotBlank(message = "ប្រភេទ Day Care មិនអាចទទេឡើយ (DAY ឬ OVERNIGHT)")
    private String careType = "DAY";

    @NotNull(message = "កាលបរិច្ឆេទចាប់ផ្តើមមិនអាចទទេឡើយ")
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "តម្លៃសេវាប្រចាំខែមិនអាចទទេឡើយ")
    @Min(value = 0, message = "តម្លៃសេវាប្រចាំខែត្រូវតែធំជាង ឬស្មើ 0")
    private BigDecimal monthlyFee = BigDecimal.ZERO;

    public CreateDaycareEnrollmentRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getCareType() {
        return careType;
    }

    public void setCareType(String careType) {
        this.careType = careType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }
}
