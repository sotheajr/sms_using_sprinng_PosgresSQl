package com.school.student;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity តំណាងឱ្យសិស្សានុសិស្ស (STUDENT)
 */
@Entity
@Table(name = "STUDENT")
public class Student extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 100)
    private String nameKm;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Column(name = "gender", nullable = false, length = 10)
    private String gender; // MALE, FEMALE

    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    @Nationalized
    @Column(name = "pob", length = 255)
    private String pob;

    @Nationalized
    @Column(name = "nationality", length = 100)
    private String nationality = "ខ្មែរ";

    @Nationalized
    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "photo", length = 500)
    private String photo;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, TRANSFERRED, GRADUATED, DROPPED

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Guardian> guardians = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("enrolledDate DESC")
    private List<Enrollment> enrollments = new ArrayList<>();

    public Student() {}

    public Student(String code, String nameKm, String nameEn, String gender, LocalDate dob, String pob, String nationality, String address, String status) {
        this.code = code;
        this.nameKm = nameKm;
        this.nameEn = nameEn;
        this.gender = gender;
        this.dob = dob;
        this.pob = pob;
        this.nationality = nationality != null ? nationality : "ខ្មែរ";
        this.address = address;
        this.status = status != null ? status : "ACTIVE";
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKm() {
        return nameKm;
    }

    public void setNameKm(String nameKm) {
        this.nameKm = nameKm;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getPob() {
        return pob;
    }

    public void setPob(String pob) {
        this.pob = pob;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Guardian> getGuardians() {
        return guardians;
    }

    public void setGuardians(List<Guardian> guardians) {
        this.guardians = guardians;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }
}
