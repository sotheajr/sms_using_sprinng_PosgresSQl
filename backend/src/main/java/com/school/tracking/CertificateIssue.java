package com.school.tracking;

import com.school.common.entity.BaseEntity;
import com.school.institution.academicyear.AcademicYear;
import com.school.score.Exam;
import com.school.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យការចេញប័ណ្ណសរសើរ (CERTIFICATE_ISSUE)
 */
@Entity
@Table(name = "CERTIFICATE_ISSUE")
public class CertificateIssue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private CertificateTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id")
    private AcademicYear academicYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @Nationalized
    @Column(name = "reason", length = 500, nullable = false)
    private String reason;

    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate;

    @Column(name = "serial_no", length = 50, nullable = false, unique = true)
    private String serialNo;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "ISSUED"; // ISSUED, REVOKED

    public CertificateIssue() {}

    public CertificateIssue(CertificateTemplate template, Student student, String reason, LocalDate issuedDate, String serialNo) {
        this.template = template;
        this.student = student;
        this.reason = reason;
        this.issuedDate = issuedDate;
        this.serialNo = serialNo;
    }

    public CertificateTemplate getTemplate() {
        return template;
    }

    public void setTemplate(CertificateTemplate template) {
        this.template = template;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(AcademicYear academicYear) {
        this.academicYear = academicYear;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
