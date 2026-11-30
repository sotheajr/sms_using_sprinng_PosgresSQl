package com.school.student.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO សម្រាប់ស្នើសុំបន្ថែមអាណាព្យាបាល
 */
public class CreateGuardianRequest {

    @NotBlank(message = "ឈ្មោះអាណាព្យាបាលមិនអាចទទេបានឡើយ")
    private String name;

    @NotBlank(message = "ទំនាក់ទំនងមិនអាចទទេបានឡើយ (ឧ. ឪពុក, ម្ដាយ)")
    private String relation;

    @NotBlank(message = "លេខទូរស័ព្ទអាណាព្យាបាលមិនអាចទទេបានឡើយ")
    private String phone;

    private String occupation;
    private Integer isPrimary = 1;

    public CreateGuardianRequest() {}

    public CreateGuardianRequest(String name, String relation, String phone, String occupation, Integer isPrimary) {
        this.name = name;
        this.relation = relation;
        this.phone = phone;
        this.occupation = occupation;
        this.isPrimary = isPrimary != null ? isPrimary : 1;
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
