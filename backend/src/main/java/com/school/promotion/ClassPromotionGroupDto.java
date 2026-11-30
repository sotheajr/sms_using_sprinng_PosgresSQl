package com.school.promotion;

import java.util.ArrayList;
import java.util.List;

public class ClassPromotionGroupDto {

    private Long classId;
    private String className;
    private Long gradeId;
    private String gradeName;
    private Long nextGradeId;
    private int totalStudents;
    private int promoteCount;
    private int retainCount;
    private int graduateCount;
    private List<PromotionItemDto> items = new ArrayList<>();

    public ClassPromotionGroupDto() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    public Long getNextGradeId() {
        return nextGradeId;
    }

    public void setNextGradeId(Long nextGradeId) {
        this.nextGradeId = nextGradeId;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getStudentCount() {
        return totalStudents;
    }

    public void setStudentCount(int studentCount) {
        this.totalStudents = studentCount;
    }

    public int getPromoteCount() {
        return promoteCount;
    }

    public void setPromoteCount(int promoteCount) {
        this.promoteCount = promoteCount;
    }

    public int getRetainCount() {
        return retainCount;
    }

    public void setRetainCount(int retainCount) {
        this.retainCount = retainCount;
    }

    public int getGraduateCount() {
        return graduateCount;
    }

    public void setGraduateCount(int graduateCount) {
        this.graduateCount = graduateCount;
    }

    public List<PromotionItemDto> getItems() {
        return items;
    }

    public void setItems(List<PromotionItemDto> items) {
        this.items = items;
    }

    public List<PromotionItemDto> getStudents() {
        return items;
    }

    public void setStudents(List<PromotionItemDto> students) {
        this.items = students;
    }
}
