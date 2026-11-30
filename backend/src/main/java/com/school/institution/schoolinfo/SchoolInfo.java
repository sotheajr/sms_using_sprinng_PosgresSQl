package com.school.institution.schoolinfo;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យព័ត៌មានទូទៅនៃគ្រឹះស្ថានសិក្សា (SCHOOL_INFO)
 */
@Entity
@Table(name = "SCHOOL_INFO")
public class SchoolInfo extends BaseEntity {

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 255)
    private String nameKm;

    @Column(name = "name_en", length = 255)
    private String nameEn;

    @Column(name = "logo", length = 500)
    private String logo;

    @Nationalized
    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Nationalized
    @Column(name = "director_name", length = 255)
    private String directorName;

    @Column(name = "stamp_image", length = 500)
    private String stampImage;

    @Column(name = "signature_image", length = 500)
    private String signatureImage;

    public SchoolInfo() {}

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

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public String getStampImage() {
        return stampImage;
    }

    public void setStampImage(String stampImage) {
        this.stampImage = stampImage;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }
}
