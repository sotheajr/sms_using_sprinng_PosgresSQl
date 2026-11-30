package com.school.calendar;

import com.school.common.entity.BaseEntity;
import com.school.institution.level.Grade;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;

/**
 * អង្គភាពតំណាងឱ្យព្រឹត្តិការណ៍សាលារៀន និងថ្ងៃឈប់សម្រាក (SCHOOL_EVENT)
 */
@Entity
@Table(name = "SCHOOL_EVENT")
public class SchoolEvent extends BaseEntity {

    @Nationalized
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "event_type", nullable = false, length = 30)
    private String type; // HOLIDAY, EXAM, EVENT, MEETING

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id")
    private Grade grade;

    @Nationalized
    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "color", length = 30)
    private String color = "#3B82F6";

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public SchoolEvent() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
