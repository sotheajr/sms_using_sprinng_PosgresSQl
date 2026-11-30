package com.school.student.dto;

import com.school.student.Guardian;

/**
 * DTO សម្រាប់ផ្តល់ព័ត៌មានអាណាព្យាបាល
 */
public class GuardianDto {
    private Long id;
    private Long studentId;
    private String name;
    private String relation;
    private String phone;
    private String occupation;
    private Integer isPrimary;

    public GuardianDto() {}

    public GuardianDto(Long id, Long studentId, String name, String relation, String phone, String occupation, Integer isPrimary) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.relation = relation;
        this.phone = phone;
        this.occupation = occupation;
        this.isPrimary = isPrimary;
    }

    public static GuardianDto fromEntity(Guardian g) {
        if (g == null) return null;
        return new GuardianDto(
                g.getId(),
                g.getStudent() != null ? g.getStudent().getId() : null,
                g.getName(),
                g.getRelation(),
                g.getPhone(),
                g.getOccupation(),
                g.getIsPrimary()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public Integer getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(Integer isPrimary) {
        this.isPrimary = isPrimary;
    }
}
