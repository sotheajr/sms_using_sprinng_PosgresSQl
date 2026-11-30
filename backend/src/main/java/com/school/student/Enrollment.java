package com.school.student;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.entity.BaseEntity;
import com.school.institution.academicyear.AcademicYear;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * Entity តំណាងឱ្យការចុះឈ្មោះចូលរៀនរបស់សិស្ស (ENROLLMENT)
 */
@Entity
@Table(name = "ENROLLMENT")
public class Enrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "enrolled_date", nullable = false)
    private LocalDate enrolledDate = LocalDate.now();

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, TRANSFERRED, DROPPED, COMPLETED

    @Nationalized
    @Column(name = "notes", length = 500)
    private String notes;

    public Enrollment() {}

    public Enrollment(Student student, SchoolClass schoolClass, AcademicYear academicYear, LocalDate enrolledDate, String status, String notes) {
        this.student = student;
        this.schoolClass = schoolClass;
        this.academicYear = academicYear;
        this.enrolledDate = enrolledDate != null ? enrolledDate : LocalDate.now();
        this.status = status != null ? status : "ACTIVE";
        this.notes = notes;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(AcademicYear academicYear) {
        this.academicYear = academicYear;
    }

    public LocalDate getEnrolledDate() {
        return enrolledDate;
    }

    public void setEnrolledDate(LocalDate enrolledDate) {
        this.enrolledDate = enrolledDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
