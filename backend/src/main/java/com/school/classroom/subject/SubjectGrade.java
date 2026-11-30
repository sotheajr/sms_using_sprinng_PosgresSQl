package com.school.classroom.subject;

import com.school.common.entity.BaseEntity;
import com.school.institution.level.Grade;
import jakarta.persistence.*;

/**
 * អង្គភាពតំណាងឱ្យការភ្ជាប់មុខវិជ្ជាទៅនឹងកម្រិតថ្នាក់ (SUBJECT_GRADE)
 */
@Entity
@Table(name = "SUBJECT_GRADE", uniqueConstraints = {
    @UniqueConstraint(name = "uq_subject_grade", columnNames = {"subject_id", "grade_id"})
})
public class SubjectGrade extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grade_id", nullable = false)
    private Grade grade;

    public SubjectGrade() {}

    public SubjectGrade(Subject subject, Grade grade) {
        this.subject = subject;
        this.grade = grade;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }
}
