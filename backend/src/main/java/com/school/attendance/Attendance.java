package com.school.attendance;

import com.school.common.entity.BaseEntity;
import com.school.student.Enrollment;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * Entity តំណាងឱ្យកំណត់ត្រាវត្តមានសិស្ស (ATTENDANCE)
 */
@Entity
@Table(name = "ATTENDANCE")
public class Attendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PRESENT, ABSENT, PERMISSION, LATE

    @Nationalized
    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "recorded_by", nullable = false, length = 100)
    private String recordedBy;

    public Attendance() {}

    public Attendance(Enrollment enrollment, LocalDate attendanceDate, String status, String note, String recordedBy) {
        this.enrollment = enrollment;
        this.attendanceDate = attendanceDate;
        this.status = status;
        this.note = note;
        this.recordedBy = recordedBy;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
}
