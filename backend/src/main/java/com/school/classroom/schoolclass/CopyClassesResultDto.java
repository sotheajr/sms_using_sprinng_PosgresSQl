package com.school.classroom.schoolclass;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO លទ្ធផលនៃការចម្លងថ្នាក់រៀន
 */
public class CopyClassesResultDto {

    private int copiedClassesCount;
    private int skippedClassesCount;
    private int copiedSubjectAssignmentsCount;
    private List<String> details = new ArrayList<>();

    public CopyClassesResultDto() {}

    public CopyClassesResultDto(int copiedClassesCount, int skippedClassesCount, int copiedSubjectAssignmentsCount) {
        this.copiedClassesCount = copiedClassesCount;
        this.skippedClassesCount = skippedClassesCount;
        this.copiedSubjectAssignmentsCount = copiedSubjectAssignmentsCount;
    }

    public int getCopiedClassesCount() {
        return copiedClassesCount;
    }

    public void setCopiedClassesCount(int copiedClassesCount) {
        this.copiedClassesCount = copiedClassesCount;
    }

    public int getSkippedClassesCount() {
        return skippedClassesCount;
    }

    public void setSkippedClassesCount(int skippedClassesCount) {
        this.skippedClassesCount = skippedClassesCount;
    }

    public int getCopiedSubjectAssignmentsCount() {
        return copiedSubjectAssignmentsCount;
    }

    public void setCopiedSubjectAssignmentsCount(int copiedSubjectAssignmentsCount) {
        this.copiedSubjectAssignmentsCount = copiedSubjectAssignmentsCount;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
