package com.school.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

/**
 * DTO សម្រាប់កែប្រែព័ត៌មានអ្នកប្រើប្រាស់
 */
public class UpdateUserRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះពេញជាភាសាខ្មែរ")
    private String fullNameKh;

    private String fullNameEn;

    private String email;

    private String phoneNumber;

    private Long branchId;

    @NotEmpty(message = "សូមជ្រើសរើសតួនាទីយ៉ាងហោចណាស់មួយ")
    private Set<String> roleCodes;

    public UpdateUserRequest() {}

    public String getFullNameKh() {
        return fullNameKh;
    }

    public void setFullNameKh(String fullNameKh) {
        this.fullNameKh = fullNameKh;
    }

    public String getFullNameEn() {
        return fullNameEn;
    }

    public void setFullNameEn(String fullNameEn) {
        this.fullNameEn = fullNameEn;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public Set<String> getRoleCodes() {
        return roleCodes;
    }

    public void setRoleCodes(Set<String> roleCodes) {
        this.roleCodes = roleCodes;
    }
}
