package com.school.inventory.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateSupplierRequest {
    @NotBlank(message = "សូមបញ្ចូលកូដអ្នកផ្គត់ផ្គង់")
    private String code;

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះអ្នកផ្គត់ផ្គង់")
    private String nameKm;

    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private Integer isActive = 1;

    public CreateSupplierRequest() {}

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

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
