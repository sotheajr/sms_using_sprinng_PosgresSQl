package com.school.user;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យតួនាទីក្នុងប្រព័ន្ធ (ROLE)
 */
@Entity
@Table(name = "ROLE")
public class Role extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Nationalized
    @Column(name = "name_kh", nullable = false, length = 100)
    private String nameKh;

    @Column(name = "name_en", nullable = false, length = 100)
    private String nameEn;

    @Nationalized
    @Column(name = "description", length = 255)
    private String description;

    public Role() {}

    public Role(String code, String nameKh, String nameEn, String description) {
        this.code = code;
        this.nameKh = nameKh;
        this.nameEn = nameEn;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKh() {
        return nameKh;
    }

    public void setNameKh(String nameKh) {
        this.nameKh = nameKh;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
