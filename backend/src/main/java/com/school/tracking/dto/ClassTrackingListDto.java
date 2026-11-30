package com.school.tracking.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO បង្ហាញបញ្ជីសៀវភៅតាមដានប្រចាំខែតាមថ្នាក់រៀន
 */
public class ClassTrackingListDto {
    private Long classId;
    private String className;
    private String trackingMonth;
    private Long totalStudents = 0L;
    private Long signedCount = 0L;
    private List<StudyTrackingDto> students = new ArrayList<>();

    public ClassTrackingListDto() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTrackingMonth() {
        return trackingMonth;
    }

    public void setTrackingMonth(String trackingMonth) {
        this.trackingMonth = trackingMonth;
    }

    public Long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(Long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Long getSignedCount() {
        return signedCount;
    }

    public void setSignedCount(Long signedCount) {
        this.signedCount = signedCount;
    }

    public List<StudyTrackingDto> getStudents() {
        return students;
    }

    public void setStudents(List<StudyTrackingDto> students) {
        this.students = students;
    }
}
