package com.school.daycare;

import com.school.common.entity.BaseEntity;
import com.school.student.Student;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "daycare_log")
public class DaycareLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "check_in", length = 20)
    private String checkIn;

    @Column(name = "check_out", length = 20)
    private String checkOut;

    @Column(name = "picked_up_by", length = 100)
    private String pickedUpBy;

    @Column(name = "note", length = 500)
    private String note;

    public DaycareLog() {
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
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

    public String getPickedUpBy() {
        return pickedUpBy;
    }

    public void setPickedUpBy(String pickedUpBy) {
        this.pickedUpBy = pickedUpBy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
