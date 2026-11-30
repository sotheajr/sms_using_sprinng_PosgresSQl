package com.school.tracking;

import com.school.common.entity.BaseEntity;
import com.school.student.Enrollment;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យសៀវភៅតាមដានការសិក្សា (STUDY_TRACKING)
 */
@Entity
@Table(name = "STUDY_TRACKING")
public class StudyTracking extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @Column(name = "tracking_month", length = 7, nullable = false)
    private String trackingMonth; // e.g. "2026-11"

    @Nationalized
    @Column(name = "teacher_remark", length = 1000)
    private String teacherRemark;

    @Column(name = "guardian_signed", nullable = false)
    private Integer guardianSigned = 0;

    @Column(name = "signed_date")
    private LocalDate signedDate;

    public StudyTracking() {}

    public StudyTracking(Enrollment enrollment, String trackingMonth, String teacherRemark) {
        this.enrollment = enrollment;
        this.trackingMonth = trackingMonth;
        this.teacherRemark = teacherRemark;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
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
