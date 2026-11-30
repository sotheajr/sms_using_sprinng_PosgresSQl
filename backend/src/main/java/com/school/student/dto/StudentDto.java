package com.school.student.dto;

import com.school.student.Student;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានសិស្ស
 */
public class StudentDto {
    private Long id;
    private String code;
    private String nameKm;
    private String nameEn;
    private String gender;
    private LocalDate dob;
    private String pob;
    private String nationality;
    private String address;
    private String photo;
    private String status;
    private Long branchId;
    private String branchName;
    private String currentClassName;
    private Long currentClassId;
    private String primaryGuardianName;
    private String primaryGuardianPhone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StudentDto() {}

    public static StudentDto fromEntity(Student s, String currentClassName, Long currentClassId, String guardianName, String guardianPhone) {
        if (s == null) return null;
        StudentDto dto = new StudentDto();
        dto.setId(s.getId());
        dto.setCode(s.getCode());
        dto.setNameKm(s.getNameKm());
        dto.setNameEn(s.getNameEn());
        dto.setGender(s.getGender());
        dto.setDob(s.getDob());
        dto.setPob(s.getPob());
        dto.setNationality(s.getNationality());
        dto.setAddress(s.getAddress());
        dto.setPhoto(s.getPhoto());
        dto.setStatus(s.getStatus());
        dto.setBranchId(s.getBranchId());
        dto.setCurrentClassName(currentClassName);
        dto.setCurrentClassId(currentClassId);
        dto.setPrimaryGuardianName(guardianName);
        dto.setPrimaryGuardianPhone(guardianPhone);
        dto.setCreatedAt(s.getCreatedAt());
        dto.setUpdatedAt(s.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCurrentClassName() {
        return currentClassName;
    }

    public void setCurrentClassName(String currentClassName) {
        this.currentClassName = currentClassName;
    }

    public Long getCurrentClassId() {
        return currentClassId;
    }

    public void setCurrentClassId(Long currentClassId) {
        this.currentClassId = currentClassId;
    }

    public String getPrimaryGuardianName() {
        return primaryGuardianName;
    }

    public void setPrimaryGuardianName(String primaryGuardianName) {
        this.primaryGuardianName = primaryGuardianName;
    }

    public String getPrimaryGuardianPhone() {
        return primaryGuardianPhone;
    }

    public void setPrimaryGuardianPhone(String primaryGuardianPhone) {
        this.primaryGuardianPhone = primaryGuardianPhone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
