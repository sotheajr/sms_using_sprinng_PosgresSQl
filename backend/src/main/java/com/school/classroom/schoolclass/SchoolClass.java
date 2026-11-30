package com.school.classroom.schoolclass;

import com.school.classroom.room.Room;
import com.school.common.entity.BaseEntity;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.level.Grade;
import com.school.staff.Staff;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.util.ArrayList;
import java.util.List;

/**
 * អង្គភាពតំណាងឱ្យថ្នាក់រៀន (CLASS)
 */
@Entity
@Table(name = "CLASS")
public class SchoolClass extends BaseEntity {

    @Nationalized
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grade_id", nullable = false)
    private Grade grade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "homeroom_teacher_id")
    private Staff homeroomTeacher;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 40;

    @Column(name = "shift", nullable = false, length = 20)
    private String shift = "MORNING"; // MORNING, AFTERNOON, EVENING

    @OneToMany(mappedBy = "schoolClass", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ClassSubjectTeacher> subjectTeachers = new ArrayList<>();

    public SchoolClass() {}

    public SchoolClass(String name, Grade grade, AcademicYear academicYear, Room room, Staff homeroomTeacher, Integer capacity, String shift, Long branchId) {
        this.name = name;
        this.grade = grade;
        this.academicYear = academicYear;
        this.room = room;
        this.homeroomTeacher = homeroomTeacher;
        this.capacity = capacity;
        this.shift = shift;
        setBranchId(branchId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(AcademicYear academicYear) {
        this.academicYear = academicYear;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Staff getHomeroomTeacher() {
        return homeroomTeacher;
    }

    public void setHomeroomTeacher(Staff homeroomTeacher) {
        this.homeroomTeacher = homeroomTeacher;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public List<ClassSubjectTeacher> getSubjectTeachers() {
        return subjectTeachers;
    }

    public void setSubjectTeachers(List<ClassSubjectTeacher> subjectTeachers) {
        this.subjectTeachers = subjectTeachers;
    }
}
