package com.school.score.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassResultSheetDto {
    private Long examId;
    private String examName;
    private String examType;
    private Long classId;
    private String className;
    private String academicYearName;
    private String termName;
    private boolean isLocked;
    private List<SubjectHeaderDto> subjects = new ArrayList<>();
    private List<StudentResultRowDto> rows = new ArrayList<>();

    public ClassResultSheetDto() {}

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

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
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

    public String getTermName() {
        return termName;
    }

    public void setTermName(String termName) {
        this.termName = termName;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("isLocked")
    public boolean isLocked() {
        return isLocked;
    }

    public boolean getLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public List<SubjectHeaderDto> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectHeaderDto> subjects) {
        this.subjects = subjects;
    }

    public List<StudentResultRowDto> getRows() {
        return rows;
    }

    public void setRows(List<StudentResultRowDto> rows) {
        this.rows = rows;
    }

    public static class SubjectHeaderDto {
        private Long subjectId;
        private String code;
        private String nameKm;
        private BigDecimal coefficient;
        private BigDecimal maxScore;

        public SubjectHeaderDto() {}

        public SubjectHeaderDto(Long subjectId, String code, String nameKm, BigDecimal coefficient, BigDecimal maxScore) {
            this.subjectId = subjectId;
            this.code = code;
            this.nameKm = nameKm;
            this.coefficient = coefficient;
            this.maxScore = maxScore;
        }

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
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
    }

    public static class StudentResultRowDto {
        private Long enrollmentId;
        private Long studentId;
        private String studentCode;
        private String studentNameKm;
        private String studentNameEn;
        private String gender;
        private String photoUrl;
        private Map<Long, BigDecimal> subjectScores = new HashMap<>();
        private BigDecimal totalScore;
        private BigDecimal totalCoefficient;
        private BigDecimal averageScore;
        private Integer rankPosition;
        private String gradeLetter;
        private boolean passed;

        public StudentResultRowDto() {}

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

        public String getPhotoUrl() {
            return photoUrl;
        }

        public void setPhotoUrl(String photoUrl) {
            this.photoUrl = photoUrl;
        }

        public Map<Long, BigDecimal> getSubjectScores() {
            return subjectScores;
        }

        public void setSubjectScores(Map<Long, BigDecimal> subjectScores) {
            this.subjectScores = subjectScores;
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

        public String getGradeLetter() {
            return gradeLetter;
        }

        public void setGradeLetter(String gradeLetter) {
            this.gradeLetter = gradeLetter;
        }

        public boolean isPassed() {
            return passed;
        }

        public void setPassed(boolean passed) {
            this.passed = passed;
        }
    }
}
