package com.school.finance.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkGenerateInvoicesResultDto {
    private int generatedCount;
    private int skippedCount;
    private List<String> generatedInvoiceNos = new ArrayList<>();
    private List<String> skippedStudentNames = new ArrayList<>();
    private String message;

    public BulkGenerateInvoicesResultDto() {}

    public int getGeneratedCount() {
        return generatedCount;
    }

    public void setGeneratedCount(int generatedCount) {
        this.generatedCount = generatedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public List<String> getGeneratedInvoiceNos() {
        return generatedInvoiceNos;
    }

    public void setGeneratedInvoiceNos(List<String> generatedInvoiceNos) {
        this.generatedInvoiceNos = generatedInvoiceNos;
    }

    public List<String> getSkippedStudentNames() {
        return skippedStudentNames;
    }

    public void setSkippedStudentNames(List<String> skippedStudentNames) {
        this.skippedStudentNames = skippedStudentNames;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
