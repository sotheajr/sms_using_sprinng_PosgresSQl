package com.school.staff;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * អង្គភាពតំណាងឱ្យបុគ្គលិក និងគ្រូបង្រៀន (STAFF)
 */
@Entity
@Table(name = "STAFF")
public class Staff extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 100)
    private String nameKm;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Column(name = "gender", nullable = false, length = 10)
    private String gender; // MALE, FEMALE

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "phone", nullable = false, unique = true, length = 50)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "position", nullable = false, length = 100)
    private String position;

    @Nationalized
    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE, ON_LEAVE, RESIGNED

    @Column(name = "photo", length = 500)
    private String photo;

    @Column(name = "sys_user_id")
    private Long sysUserId;

    @OneToMany(mappedBy = "staff", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("startDate DESC")
    private List<StaffContract> contracts = new ArrayList<>();

    @OneToMany(mappedBy = "staff", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("graduatedYear DESC")
    private List<StaffEducation> educations = new ArrayList<>();

    @OneToMany(mappedBy = "staff", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("startDate DESC")
    private List<StaffExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "staff", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("id DESC")
    private List<StaffDocument> documents = new ArrayList<>();

    public Staff() {}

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Long getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Long sysUserId) {
        this.sysUserId = sysUserId;
    }

    public List<StaffContract> getContracts() {
        return contracts;
    }

    public void setContracts(List<StaffContract> contracts) {
        this.contracts = contracts;
    }

    public List<StaffEducation> getEducations() {
        return educations;
    }

    public void setEducations(List<StaffEducation> educations) {
        this.educations = educations;
    }

    public List<StaffExperience> getExperiences() {
        return experiences;
    }

    public void setExperiences(List<StaffExperience> experiences) {
        this.experiences = experiences;
    }

    public List<StaffDocument> getDocuments() {
        return documents;
    }

    public void setDocuments(List<StaffDocument> documents) {
        this.documents = documents;
    }
}
