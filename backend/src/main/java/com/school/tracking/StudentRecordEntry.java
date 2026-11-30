package com.school.tracking;

import com.school.common.entity.BaseEntity;
import com.school.student.Student;
import com.school.user.SysUser;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យកំណត់ត្រាសិស្សសម្រាប់សៀវភៅសិក្ខាគារិក (STUDENT_RECORD_ENTRY)
 */
@Entity
@Table(name = "STUDENT_RECORD_ENTRY")
public class StudentRecordEntry extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "entry_type", length = 50, nullable = false)
    private String entryType; // CONDUCT, ACADEMIC, TRANSFER, AWARD, DISCIPLINE, HEALTH

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Nationalized
    @Column(name = "description", length = 1000, nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private SysUser recordedBy;

    public StudentRecordEntry() {}

    public StudentRecordEntry(Student student, String entryType, LocalDate entryDate, String description, SysUser recordedBy) {
        this.student = student;
        this.entryType = entryType;
        this.entryDate = entryDate;
        this.description = description;
        this.recordedBy = recordedBy;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SysUser getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(SysUser recordedBy) {
        this.recordedBy = recordedBy;
    }
}
