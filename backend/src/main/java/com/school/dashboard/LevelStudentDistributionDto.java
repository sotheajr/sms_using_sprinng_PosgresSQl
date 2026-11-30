package com.school.dashboard;

public class LevelStudentDistributionDto {

    private Long levelId;
    private String levelNameKm;
    private String levelCode;
    private long studentCount;

    public LevelStudentDistributionDto() {}

    public LevelStudentDistributionDto(Long levelId, String levelNameKm, String levelCode, long studentCount) {
        this.levelId = levelId;
        this.levelNameKm = levelNameKm;
        this.levelCode = levelCode;
        this.studentCount = studentCount;
    }

    public Long getLevelId() {
        return levelId;
    }

    public void setLevelId(Long levelId) {
        this.levelId = levelId;
    }

    public String getLevelNameKm() {
        return levelNameKm;
    }

    public void setLevelNameKm(String levelNameKm) {
        this.levelNameKm = levelNameKm;
    }

    public String getLevelCode() {
        return levelCode;
    }

    public void setLevelCode(String levelCode) {
        this.levelCode = levelCode;
    }

    public long getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(long studentCount) {
        this.studentCount = studentCount;
    }
}
