package com.school.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO សម្រាប់ស្នើសុំកែប្រែព័ត៌មានសិស្ស
 */
public class UpdateStudentRequest {

    @NotBlank(message = "ឈ្មោះសិស្សជាភាសាខ្មែរមិនអាចទទេបានឡើយ")
    private String nameKm;

    private String nameEn;

    @NotBlank(message = "ភេទមិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^(MALE|FEMALE)$", message = "ភេទត្រូវតែជា MALE ឬ FEMALE")
    private String gender;

    @NotNull(message = "ថ្ងៃខែឆ្នាំកំណើតមិនអាចទទេបានឡើយ")
    private LocalDate dob;

    private String pob;
    private String nationality;
    private String address;
    private String photo;

    @Pattern(regexp = "^(ACTIVE|TRANSFERRED|GRADUATED|DROPPED)$", message = "ស្ថានភាពមិនត្រឹមត្រូវ")
    private String status;

    private Long branchId;

    private List<CreateGuardianRequest> guardians;

    public UpdateStudentRequest() {}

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

    public List<CreateGuardianRequest> getGuardians() {
        return guardians;
    }

    public void setGuardians(List<CreateGuardianRequest> guardians) {
        this.guardians = guardians;
    }
}
