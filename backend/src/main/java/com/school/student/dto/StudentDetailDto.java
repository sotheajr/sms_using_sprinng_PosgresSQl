package com.school.student.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានលម្អិតពេញលេញរបស់សិស្ស (ប្រវត្តិរូប, អាណាព្យាបាល, ប្រវត្តិចុះឈ្មោះ, កាតសិស្ស)
 */
public class StudentDetailDto {
    private StudentDto student;
    private List<GuardianDto> guardians = new ArrayList<>();
    private List<EnrollmentDto> enrollmentHistory = new ArrayList<>();
    private IdCardIssueDto activeIdCard;

    public StudentDetailDto() {}

    public StudentDetailDto(StudentDto student, List<GuardianDto> guardians, List<EnrollmentDto> enrollmentHistory, IdCardIssueDto activeIdCard) {
        this.student = student;
        this.guardians = guardians != null ? guardians : new ArrayList<>();
        this.enrollmentHistory = enrollmentHistory != null ? enrollmentHistory : new ArrayList<>();
        this.activeIdCard = activeIdCard;
    }

    public StudentDto getStudent() {
        return student;
    }

    public void setStudent(StudentDto student) {
        this.student = student;
    }

    public List<GuardianDto> getGuardians() {
        return guardians;
    }

    public void setGuardians(List<GuardianDto> guardians) {
        this.guardians = guardians;
    }

    public List<EnrollmentDto> getEnrollmentHistory() {
        return enrollmentHistory;
    }

    public void setEnrollmentHistory(List<EnrollmentDto> enrollmentHistory) {
        this.enrollmentHistory = enrollmentHistory;
    }

    public IdCardIssueDto getActiveIdCard() {
        return activeIdCard;
    }

    public void setActiveIdCard(IdCardIssueDto activeIdCard) {
        this.activeIdCard = activeIdCard;
    }
}
