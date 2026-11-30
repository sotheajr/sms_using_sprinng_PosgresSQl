package com.school.staff;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យកម្រិតវប្បធម៌ និងការអប់រំរបស់បុគ្គលិក (STAFF_EDUCATION)
 */
@Entity
@Table(name = "STAFF_EDUCATION")
public class StaffEducation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Nationalized
    @Column(name = "degree", nullable = false, length = 100)
    private String degree;

    @Nationalized
    @Column(name = "institution", nullable = false, length = 255)
    private String institution;

    @Nationalized
    @Column(name = "major", length = 100)
    private String major;

    @Column(name = "graduated_year")
    private Integer graduatedYear;

    public StaffEducation() {}

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public Integer getGraduatedYear() {
        return graduatedYear;
    }

    public void setGraduatedYear(Integer graduatedYear) {
        this.graduatedYear = graduatedYear;
    }
}
