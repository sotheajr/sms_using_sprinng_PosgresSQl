package com.school.institution.level;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យថ្នាក់រៀន (GRADE) ក្រោមចំណុះកម្រិតសិក្សា
 */
@Entity
@Table(name = "GRADE")
public class Grade extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "edu_level_id", nullable = false)
    private EduLevel eduLevel;

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 255)
    private String nameKm;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 1;

    @Column(name = "next_grade_id")
    private Long nextGradeId;

    public Grade() {}

    public EduLevel getEduLevel() {
        return eduLevel;
    }

    public void setEduLevel(EduLevel eduLevel) {
        this.eduLevel = eduLevel;
    }

    public String getNameKm() {
        return nameKm;
    }

    public void setNameKm(String nameKm) {
        this.nameKm = nameKm;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getNextGradeId() {
        return nextGradeId;
    }

    public void setNextGradeId(Long nextGradeId) {
        this.nextGradeId = nextGradeId;
    }
}
