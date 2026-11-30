package com.school.score;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.entity.BaseEntity;
import com.school.institution.academicyear.AcademicYear;
import com.school.student.Enrollment;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

/**
 * អង្គភាពតំណាងឱ្យតារាងកិត្តិយស (HONOR_ROLL)
 * ប្រភេទ Honor Type៖ CLASS_TOP, GRADE_TOP, TERM_TOP, YEAR_TOP
 */
@Entity
@Table(name = "HONOR_ROLL")
public class HonorRoll extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition;

    @Column(name = "total_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "average_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal averageScore;

    @Column(name = "grade_letter", nullable = false, length = 10)
    private String gradeLetter;

    @Nationalized
    @Column(name = "honor_title_km", nullable = false, length = 255)
    private String honorTitleKm;

    @Column(name = "honor_type", nullable = false, length = 20)
    private String honorType = "CLASS_TOP"; // CLASS_TOP, GRADE_TOP, TERM_TOP, YEAR_TOP

    public HonorRoll() {}

    public HonorRoll(Exam exam, SchoolClass schoolClass, Enrollment enrollment, AcademicYear academicYear,
                     Integer rankPosition, BigDecimal totalScore, BigDecimal averageScore,
                     String gradeLetter, String honorTitleKm, String honorType) {
        this.exam = exam;
        this.schoolClass = schoolClass;
        this.enrollment = enrollment;
        this.academicYear = academicYear;
        this.rankPosition = rankPosition;
        this.totalScore = totalScore;
        this.averageScore = averageScore;
        this.gradeLetter = gradeLetter;
        this.honorTitleKm = honorTitleKm;
        this.honorType = honorType != null ? honorType : "CLASS_TOP";
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(AcademicYear academicYear) {
        this.academicYear = academicYear;
    }

    public Integer getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(Integer rankPosition) {
        this.rankPosition = rankPosition;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public String getHonorTitleKm() {
        return honorTitleKm;
    }

    public void setHonorTitleKm(String honorTitleKm) {
        this.honorTitleKm = honorTitleKm;
    }

    public String getHonorType() {
        return honorType;
    }

    public void setHonorType(String honorType) {
        this.honorType = honorType;
    }
}
