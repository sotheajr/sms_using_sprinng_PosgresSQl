package com.school.tracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * សំណើសុំរក្សាទុកសៀវភៅតាមដានការសិក្សា
 */
public class SaveStudyTrackingRequest {

    @NotNull(message = "សូមបញ្ជាក់ Enrollment ID")
    private Long enrollmentId;

    @NotBlank(message = "សូមបញ្ជាក់ខែតាមដាន (YYYY-MM)")
    private String trackingMonth;

    private String teacherRemark;

    private Integer guardianSigned = 0;

    private LocalDate signedDate;

    public SaveStudyTrackingRequest() {}

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public String getTrackingMonth() {
        return trackingMonth;
    }

    public void setTrackingMonth(String trackingMonth) {
        this.trackingMonth = trackingMonth;
    }

    public String getTeacherRemark() {
        return teacherRemark;
    }

    public void setTeacherRemark(String teacherRemark) {
        this.teacherRemark = teacherRemark;
    }

    public Integer getGuardianSigned() {
        return guardianSigned;
    }

    public void setGuardianSigned(Integer guardianSigned) {
        this.guardianSigned = guardianSigned;
    }

    public LocalDate getSignedDate() {
        return signedDate;
    }

    public void setSignedDate(LocalDate signedDate) {
        this.signedDate = signedDate;
    }
}
