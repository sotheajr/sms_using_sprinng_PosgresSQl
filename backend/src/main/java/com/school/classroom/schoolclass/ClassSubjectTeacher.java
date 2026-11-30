package com.school.classroom.schoolclass;

import com.school.classroom.subject.Subject;
import com.school.common.entity.BaseEntity;
import com.school.staff.Staff;
import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * អង្គភាពតំណាងឱ្យការចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (CLASS_SUBJECT_TEACHER)
 */
@Entity
@Table(name = "CLASS_SUBJECT_TEACHER", uniqueConstraints = {
    @UniqueConstraint(name = "uq_class_subject", columnNames = {"class_id", "subject_id"})
})
public class ClassSubjectTeacher extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Staff teacher;

    @Column(name = "hours_per_week", nullable = false, precision = 4, scale = 1)
    private BigDecimal hoursPerWeek = BigDecimal.valueOf(2.0);

    public ClassSubjectTeacher() {}

    public ClassSubjectTeacher(SchoolClass schoolClass, Subject subject, Staff teacher, BigDecimal hoursPerWeek) {
        this.schoolClass = schoolClass;
        this.subject = subject;
        this.teacher = teacher;
        this.hoursPerWeek = hoursPerWeek;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Staff getTeacher() {
        return teacher;
    }

    public void setTeacher(Staff teacher) {
        this.teacher = teacher;
    }

    public BigDecimal getHoursPerWeek() {
        return hoursPerWeek;
    }

    public void setHoursPerWeek(BigDecimal hoursPerWeek) {
        this.hoursPerWeek = hoursPerWeek;
    }
}
