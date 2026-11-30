package com.school.institution.level;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.util.ArrayList;
import java.util.List;

/**
 * អង្គភាពតំណាងឱ្យកម្រិតសិក្សា (EDU_LEVEL)
 * ជៀសវាងពាក្យ Reserved Word 'LEVEL' របស់ Oracle
 */
@Entity
@Table(name = "EDU_LEVEL")
public class EduLevel extends BaseEntity {

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 255)
    private String nameKm;

    @Column(name = "name_en", length = 255)
    private String nameEn;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 1;

    @OneToMany(mappedBy = "eduLevel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<Grade> grades = new ArrayList<>();

    public EduLevel() {}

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

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<Grade> getGrades() {
        return grades;
    }

    public void setGrades(List<Grade> grades) {
        this.grades = grades;
    }
}
