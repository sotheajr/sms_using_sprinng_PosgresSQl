package com.school.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReceiptDto {
    private String receiptNo;
    private String invoiceNo;
    private String schoolNameKm;
    private String schoolPhone;
    private String schoolAddress;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String className;
    private LocalDateTime paidAt;
    private String paymentMethod;
    private BigDecimal amountPaid;
    private String currency;
    private BigDecimal exchangeRate;
    private BigDecimal amountKhr;
    private BigDecimal invoiceTotal;
    private BigDecimal previousPaid;
    private BigDecimal remainingBalance;
    private String receivedByName;
    private String note;
    private List<InvoiceLineDto> invoiceLines = new ArrayList<>();

    public ReceiptDto() {}

    public String getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(String receiptNo) {
        this.receiptNo = receiptNo;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public String getSchoolNameKm() {
        return schoolNameKm;
    }

    public void setSchoolNameKm(String schoolNameKm) {
        this.schoolNameKm = schoolNameKm;
    }

    public String getSchoolPhone() {
        return schoolPhone;
    }

    public void setSchoolPhone(String schoolPhone) {
        this.schoolPhone = schoolPhone;
    }

    public String getSchoolAddress() {
        return schoolAddress;
    }

    public void setSchoolAddress(String schoolAddress) {
        this.schoolAddress = schoolAddress;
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public BigDecimal getAmountKhr() {
        return amountKhr;
    }

    public void setAmountKhr(BigDecimal amountKhr) {
        this.amountKhr = amountKhr;
    }

    public BigDecimal getInvoiceTotal() {
        return invoiceTotal;
    }

    public void setInvoiceTotal(BigDecimal invoiceTotal) {
        this.invoiceTotal = invoiceTotal;
    }

    public BigDecimal getPreviousPaid() {
        return previousPaid;
    }

    public void setPreviousPaid(BigDecimal previousPaid) {
        this.previousPaid = previousPaid;
    }

    public BigDecimal getRemainingBalance() {
        return remainingBalance;
    }

    public void setRemainingBalance(BigDecimal remainingBalance) {
        this.remainingBalance = remainingBalance;
    }

    public String getReceivedByName() {
        return receivedByName;
    }

    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<InvoiceLineDto> getInvoiceLines() {
        return invoiceLines;
    }

    public void setInvoiceLines(List<InvoiceLineDto> invoiceLines) {
        this.invoiceLines = invoiceLines;
    }
}
