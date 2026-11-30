package com.school.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * DTO សម្រាប់បង្កើតអ្នកប្រើប្រាស់ថ្មី
 */
public class CreateUserRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះគណនី (Username)")
    @Size(min = 3, max = 50, message = "ឈ្មោះគណនីត្រូវមានពី ៣ ដល់ ៥០ តួអក្សរ")
    private String username;

    @NotBlank(message = "សូមបញ្ចូលពាក្យសម្ងាត់ (Password)")
    @Size(min = 6, message = "ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច ៦ តួអក្សរ")
    private String password;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះពេញជាភាសាខ្មែរ")
    private String fullNameKh;

    private String fullNameEn;

    private String email;

    private String phoneNumber;

    private Long branchId = 1L;

    @NotEmpty(message = "សូមជ្រើសរើសតួនាទីយ៉ាងហោចណាស់មួយ")
    private Set<String> roleCodes;

    public CreateUserRequest() {}

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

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
