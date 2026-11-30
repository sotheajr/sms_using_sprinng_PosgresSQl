package com.school.auth;

import java.util.List;

/**
 * DTO បង្ហាញព័ត៌មានលម្អិតរបស់អ្នកប្រើប្រាស់ដែលកំពុង Login
 */
public class UserProfileResponse {

    private Long id;
    private String username;
    private String fullNameKh;
    private String fullNameEn;
    private String email;
    private String phoneNumber;
    private String avatarUrl;
    private Long branchId;
    private List<String> roles;

    public UserProfileResponse() {}

    public UserProfileResponse(Long id, String username, String fullNameKh, String fullNameEn,
                               String email, String phoneNumber, String avatarUrl,
                               Long branchId, List<String> roles) {
        this.id = id;
        this.username = username;
        this.fullNameKh = fullNameKh;
        this.fullNameEn = fullNameEn;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.avatarUrl = avatarUrl;
        this.branchId = branchId;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
