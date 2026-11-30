package com.school.student.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO សម្រាប់ផ្តល់លទ្ធផលនាំចូល Excel និងរបាយការណ៍កំហុស
 */
public class ExcelImportResultDto {
    private int totalRows;
    private int importedCount;
    private int skippedCount;
    private List<String> errors = new ArrayList<>();

    public ExcelImportResultDto() {}

    public ExcelImportResultDto(int totalRows, int importedCount, int skippedCount, List<String> errors) {
        this.totalRows = totalRows;
        this.importedCount = importedCount;
        this.skippedCount = skippedCount;
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getImportedCount() {
        return importedCount;
    }

    public void setImportedCount(int importedCount) {
        this.importedCount = importedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
