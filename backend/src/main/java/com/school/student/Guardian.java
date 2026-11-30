package com.school.student;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * Entity តំណាងឱ្យអាណាព្យាបាលសិស្ស (GUARDIAN)
 */
@Entity
@Table(name = "GUARDIAN")
public class Guardian extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Nationalized
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Nationalized
    @Column(name = "relation", nullable = false, length = 50)
    private String relation;

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Nationalized
    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "is_primary", nullable = false)
    private Integer isPrimary = 1;

    public Guardian() {}

    public Guardian(Student student, String name, String relation, String phone, String occupation, Integer isPrimary) {
        this.student = student;
        this.name = name;
        this.relation = relation;
        this.phone = phone;
        this.occupation = occupation;
        this.isPrimary = isPrimary != null ? isPrimary : 1;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public Integer getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(Integer isPrimary) {
        this.isPrimary = isPrimary;
    }
}
