package com.school.staff.attendance;

import com.school.common.entity.BaseEntity;
import com.school.staff.Staff;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យវត្តមានបុគ្គលិកប្រចាំថ្ងៃ (STAFF_ATTENDANCE)
 */
@Entity
@Table(name = "STAFF_ATTENDANCE", uniqueConstraints = {
    @UniqueConstraint(name = "uq_staff_att_staff_date", columnNames = {"staff_id", "attendance_date"})
})
public class StaffAttendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PRESENT, ABSENT, LATE, LEAVE, MISSION

    @Column(name = "check_in", length = 10)
    private String checkIn;

    @Column(name = "check_out", length = 10)
    private String checkOut;

    @Nationalized
    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "recorded_by", nullable = false, length = 100)
    private String recordedBy;

    public StaffAttendance() {}

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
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

    public String getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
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
