package com.school.classroom.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * សំណើបង្កើតបន្ទប់រៀនថ្មី
 */
public class CreateRoomRequest {

    @NotBlank(message = "ឈ្មោះបន្ទប់មិនអាចទទេបានឡើយ")
    @Size(max = 100, message = "ឈ្មោះបន្ទប់មិនអាចលើសពី 100 តួអក្សរបានឡើយ")
    private String name;

    @NotNull(message = "ចំណុះបន្ទប់មិនអាចទទេបានឡើយ")
    @Min(value = 1, message = "ចំណុះបន្ទប់ត្រូវតែធំជាង 0")
    private Integer capacity;

    @NotBlank(message = "ប្រភេទបន្ទប់មិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^(CLASSROOM|LAB|LIBRARY|OTHER)$", message = "ប្រភេទបន្ទប់ត្រូវតែជា CLASSROOM, LAB, LIBRARY, ឬ OTHER")
    private String type = "CLASSROOM";

    private Long branchId;

    private Integer isActive = 1;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
