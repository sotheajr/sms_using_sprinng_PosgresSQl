package com.school.tracking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO សម្រាប់សៀវភៅតាមដានការសិក្សាប្រចាំខែ (Study Tracking Book DTO)
 * ទាញយកស្ថិតិវត្តមាន និងពិន្ទុ/ចំណាត់ថ្នាក់ដោយស្វ័យប្រវត្តិ
 */
public class StudyTrackingDto {
    private Long id;
    private Long enrollmentId;
    private Long studentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String gender;
    private String photo;
    private Long classId;
    private String className;
    private String academicYearName;
    private String trackingMonth; // e.g. "2026-11"
    private String teacherRemark;
    private Integer guardianSigned = 0;
    private LocalDate signedDate;

    // ស្ថិតិវត្តមានទាញយកស្វ័យប្រវត្តិពី ATTENDANCE
    private long daysPresent = 0;
    private long daysAbsent = 0;
    private long daysPermission = 0;
    private long daysLate = 0;
    private long totalSchoolDays = 0;
    private double attendancePercentage = 0.0;

    // ស្ថិតិពិន្ទុ និងចំណាត់ថ្នាក់ទាញយកស្វ័យប្រវត្តិពី SCORE / RESULT_SUMMARY
    private Long examId;
    private String examName;
    private BigDecimal totalScore;
    private BigDecimal averageScore;
    private Integer rankPosition;
    private String gradeLetter;
    private Boolean passed;
    private List<SubjectScoreItemDto> subjectScores = new ArrayList<>();

    // ព័ត៌មានសាលាសម្រាប់ទម្រង់បោះពុម្ព
    private String schoolNameKm;
    private String schoolNameEn;
    private String schoolLogo;
    private String directorName;

    public StudyTrackingDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentNameKm() {
        return studentNameKm;
    }

    public void setStudentNameKm(String studentNameKm) {
        this.studentNameKm = studentNameKm;
    }

    public String getStudentNameEn() {
        return studentNameEn;
    }

    public void setStudentNameEn(String studentNameEn) {
        this.studentNameEn = studentNameEn;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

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

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public String getTrackingMonth() {
        return trackingMonth;
    }

    public void setTrackingMonth(String trackingMonth) {
        this.trackingMonth = trackingMonth;
    }

    public String getTeacherRemark() {
        return teacherRemark;
    }

    public void setTeacherRemark(String teacherRemark) {
        this.teacherRemark = teacherRemark;
    }

    public Integer getGuardianSigned() {
        return guardianSigned;
    }

    public void setGuardianSigned(Integer guardianSigned) {
        this.guardianSigned = guardianSigned;
    }

    public LocalDate getSignedDate() {
        return signedDate;
    }

    public void setSignedDate(LocalDate signedDate) {
        this.signedDate = signedDate;
    }

    public long getDaysPresent() {
        return daysPresent;
    }

    public void setDaysPresent(long daysPresent) {
        this.daysPresent = daysPresent;
    }

    public long getDaysAbsent() {
        return daysAbsent;
    }

    public void setDaysAbsent(long daysAbsent) {
        this.daysAbsent = daysAbsent;
    }

    public long getDaysPermission() {
        return daysPermission;
    }

    public void setDaysPermission(long daysPermission) {
        this.daysPermission = daysPermission;
    }

    public long getDaysLate() {
        return daysLate;
    }

    public void setDaysLate(long daysLate) {
        this.daysLate = daysLate;
    }

    public long getTotalSchoolDays() {
        return totalSchoolDays;
    }

    public void setTotalSchoolDays(long totalSchoolDays) {
        this.totalSchoolDays = totalSchoolDays;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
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

    public Integer getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(Integer rankPosition) {
        this.rankPosition = rankPosition;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }

    public List<SubjectScoreItemDto> getSubjectScores() {
        return subjectScores;
    }

    public void setSubjectScores(List<SubjectScoreItemDto> subjectScores) {
        this.subjectScores = subjectScores;
    }

    public String getSchoolNameKm() {
        return schoolNameKm;
    }

    public void setSchoolNameKm(String schoolNameKm) {
        this.schoolNameKm = schoolNameKm;
    }

    public String getSchoolNameEn() {
        return schoolNameEn;
    }

    public void setSchoolNameEn(String schoolNameEn) {
        this.schoolNameEn = schoolNameEn;
    }

    public String getSchoolLogo() {
        return schoolLogo;
    }

    public void setSchoolLogo(String schoolLogo) {
        this.schoolLogo = schoolLogo;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }
}
