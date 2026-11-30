package com.school.finance.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CashierStudentDto {
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String gender;
    private String className;
    private String phone;
    private BigDecimal totalOutstandingBalance;
    private List<InvoiceDto> outstandingInvoices = new ArrayList<>();

    public CashierStudentDto() {}

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentNameKm() {
        return studentNameKm;
    }

    public void setStudentNameKm(String studentNameKm) {
        this.studentNameKm = studentNameKm;
    }

    public String getStudentNameEn() {
        return studentNameEn;
    }

    public void setStudentNameEn(String studentNameEn) {
        this.studentNameEn = studentNameEn;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public BigDecimal getTotalOutstandingBalance() {
        return totalOutstandingBalance;
    }

    public void setTotalOutstandingBalance(BigDecimal totalOutstandingBalance) {
        this.totalOutstandingBalance = totalOutstandingBalance;
    }

    public List<InvoiceDto> getOutstandingInvoices() {
        return outstandingInvoices;
    }

    public void setOutstandingInvoices(List<InvoiceDto> outstandingInvoices) {
        this.outstandingInvoices = outstandingInvoices;
    }
}
