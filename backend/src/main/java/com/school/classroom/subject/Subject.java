package com.school.classroom.subject;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * អង្គភាពតំណាងឱ្យមុខវិជ្ជាសិក្សា (SUBJECT)
 */
@Entity
@Table(name = "SUBJECT")
public class Subject extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Nationalized
    @Column(name = "name_km", nullable = false, length = 255)
    private String nameKm;

    @Column(name = "name_en", length = 255)
    private String nameEn;

    @Column(name = "coefficient", nullable = false, precision = 4, scale = 2)
    private BigDecimal coefficient = BigDecimal.valueOf(1.00);

    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore = BigDecimal.valueOf(100.00);

    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SubjectGrade> subjectGrades = new ArrayList<>();

    public Subject() {}

    public Subject(String code, String nameKm, String nameEn, BigDecimal coefficient, BigDecimal maxScore) {
        this.code = code;
        this.nameKm = nameKm;
        this.nameEn = nameEn;
        this.coefficient = coefficient;
        this.maxScore = maxScore;
    }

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

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public BigDecimal getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(BigDecimal coefficient) {
        this.coefficient = coefficient;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public List<SubjectGrade> getSubjectGrades() {
        return subjectGrades;
    }

    public void setSubjectGrades(List<SubjectGrade> subjectGrades) {
        this.subjectGrades = subjectGrades;
    }
}
