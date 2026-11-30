package com.school.transport.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkAssignBusResultDto {
    private int assignedCount = 0;
    private int skippedCount = 0;
    private List<String> skippedStudentNames = new ArrayList<>();
    private String message;

    public BulkAssignBusResultDto() {
    }

    public int getAssignedCount() {
        return assignedCount;
    }

    public void setAssignedCount(int assignedCount) {
        this.assignedCount = assignedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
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
