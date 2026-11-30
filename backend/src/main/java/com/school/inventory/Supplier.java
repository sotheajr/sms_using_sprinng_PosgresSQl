package com.school.inventory;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អ្នកផ្គត់ផ្គង់ (SUPPLIER)
 */
@Entity
@Table(name = "supplier")
public class Supplier extends BaseEntity {

    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "name_km", length = 150, nullable = false)
    private String nameKm;

    @Nationalized
    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Nationalized
    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public Supplier() {}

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
