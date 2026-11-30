package com.school.letter;

import com.school.common.entity.BaseEntity;
import com.school.staff.Staff;
import com.school.student.Student;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "letter_issue")
public class LetterIssue extends BaseEntity {

    @Column(name = "letter_no", nullable = false, length = 50)
    private String letterNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private LetterTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private Staff staff;

    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate;

    @Column(name = "issued_by", nullable = false, length = 100)
    private String issuedBy;

    @Lob
    @Column(name = "content_snapshot", nullable = false)
    private String contentSnapshot;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ISSUED"; // ISSUED, CANCELLED

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    public LetterIssue() {
    }

    public String getLetterNo() {
        return letterNo;
    }

    public void setLetterNo(String letterNo) {
        this.letterNo = letterNo;
    }

    public LetterTemplate getTemplate() {
        return template;
    }

    public void setTemplate(LetterTemplate template) {
        this.template = template;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }

    public String getContentSnapshot() {
        return contentSnapshot;
    }

    public void setContentSnapshot(String contentSnapshot) {
        this.contentSnapshot = contentSnapshot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}
