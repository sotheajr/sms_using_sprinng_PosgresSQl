package com.school.student;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Entity តំណាងឱ្យការចេញកាតសិស្ស (ID_CARD_ISSUE)
 */
@Entity
@Table(name = "ID_CARD_ISSUE")
public class IdCardIssue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "card_no", nullable = false, unique = true, length = 50)
    private String cardNo;

    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate = LocalDate.now();

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private IdCardTemplate template;

    public IdCardIssue() {}

    public IdCardIssue(Student student, String cardNo, LocalDate issuedDate, LocalDate expiryDate, IdCardTemplate template) {
        this.student = student;
        this.cardNo = cardNo;
        this.issuedDate = issuedDate != null ? issuedDate : LocalDate.now();
        this.expiryDate = expiryDate;
        this.template = template;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public IdCardTemplate getTemplate() {
        return template;
    }

    public void setTemplate(IdCardTemplate template) {
        this.template = template;
    }
}
