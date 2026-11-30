package com.school.score.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportCardDto {
    // School info
    private String schoolNameKm;
    private String schoolNameEn;
    private String address;
    private String phone;
    private String directorName;
    private String logoUrl;
    private String stampUrl;
    private String signatureUrl;

    // Student & Class info
    private Long studentId;
    private Long enrollmentId;
    private String studentCode;
    private String studentNameKm;
    private String studentNameEn;
    private String gender;
    private LocalDate dob;
    private String className;
    private String gradeNameKm;
    private String academicYearName;
    private String termName;
    private String examName;
    private String homeroomTeacherName;

    // Subject lines
    private List<SubjectScoreLineDto> subjects = new ArrayList<>();

    // Summary totals
    private BigDecimal totalScore;
    private BigDecimal totalCoefficient;
    private BigDecimal averageScore;
    private Integer rankPosition;
    private Integer totalStudentsInClass;
    private String gradeLetter;
    private String descriptionKm;
    private boolean passed;

    // Attendance stats
    private Integer attendancePresentCount = 0;
    private Integer attendanceAbsentCount = 0;
    private Integer attendancePermissionCount = 0;
    private Integer attendanceLateCount = 0;

    public ReportCardDto() {}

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getStampUrl() {
        return stampUrl;
    }

    public void setStampUrl(String stampUrl) {
        this.stampUrl = stampUrl;
    }

    public String getSignatureUrl() {
        return signatureUrl;
    }

    public void setSignatureUrl(String signatureUrl) {
        this.signatureUrl = signatureUrl;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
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

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGradeNameKm() {
        return gradeNameKm;
    }

    public void setGradeNameKm(String gradeNameKm) {
        this.gradeNameKm = gradeNameKm;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public String getTermName() {
        return termName;
    }

    public void setTermName(String termName) {
        this.termName = termName;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getHomeroomTeacherName() {
        return homeroomTeacherName;
    }

    public void setHomeroomTeacherName(String homeroomTeacherName) {
        this.homeroomTeacherName = homeroomTeacherName;
    }

    public List<SubjectScoreLineDto> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectScoreLineDto> subjects) {
        this.subjects = subjects;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getTotalCoefficient() {
        return totalCoefficient;
    }

    public void setTotalCoefficient(BigDecimal totalCoefficient) {
        this.totalCoefficient = totalCoefficient;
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

    public Integer getTotalStudentsInClass() {
        return totalStudentsInClass;
    }

    public void setTotalStudentsInClass(Integer totalStudentsInClass) {
        this.totalStudentsInClass = totalStudentsInClass;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public String getDescriptionKm() {
        return descriptionKm;
    }

    public void setDescriptionKm(String descriptionKm) {
        this.descriptionKm = descriptionKm;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public Integer getAttendancePresentCount() {
        return attendancePresentCount;
    }

    public void setAttendancePresentCount(Integer attendancePresentCount) {
        this.attendancePresentCount = attendancePresentCount;
    }

    public Integer getAttendanceAbsentCount() {
        return attendanceAbsentCount;
    }

    public void setAttendanceAbsentCount(Integer attendanceAbsentCount) {
        this.attendanceAbsentCount = attendanceAbsentCount;
    }

    public Integer getAttendancePermissionCount() {
        return attendancePermissionCount;
    }

    public void setAttendancePermissionCount(Integer attendancePermissionCount) {
        this.attendancePermissionCount = attendancePermissionCount;
    }

    public Integer getAttendanceLateCount() {
        return attendanceLateCount;
    }

    public void setAttendanceLateCount(Integer attendanceLateCount) {
        this.attendanceLateCount = attendanceLateCount;
    }

    public static class SubjectScoreLineDto {
        private Long subjectId;
        private String subjectNameKm;
        private BigDecimal coefficient;
        private BigDecimal maxScore;
        private BigDecimal scoreValue;
        private BigDecimal weightedScore;
        private String gradeLetter;
        private String teacherName;

        public SubjectScoreLineDto() {}

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public String getSubjectNameKm() {
            return subjectNameKm;
        }

        public void setSubjectNameKm(String subjectNameKm) {
            this.subjectNameKm = subjectNameKm;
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

        public BigDecimal getScoreValue() {
            return scoreValue;
        }

        public void setScoreValue(BigDecimal scoreValue) {
            this.scoreValue = scoreValue;
        }

        public BigDecimal getWeightedScore() {
            return weightedScore;
        }

        public void setWeightedScore(BigDecimal weightedScore) {
            this.weightedScore = weightedScore;
        }

        public String getGradeLetter() {
            return gradeLetter;
        }

        public void setGradeLetter(String gradeLetter) {
            this.gradeLetter = gradeLetter;
        }

        public String getTeacherName() {
            return teacherName;
        }

        public void setTeacherName(String teacherName) {
            this.teacherName = teacherName;
        }
    }
}
