package com.school.classroom.schoolclass;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * សំណើបង្កើតថ្នាក់រៀនថ្មី
 */
public class CreateClassRequest {

    @NotBlank(message = "ឈ្មោះថ្នាក់រៀនមិនអាចទទេបានឡើយ")
    @Size(max = 100, message = "ឈ្មោះថ្នាក់រៀនមិនអាចលើសពី 100 តួអក្សរបានឡើយ")
    private String name;

    @NotNull(message = "សូមជ្រើសរើសកម្រិតថ្នាក់")
    private Long gradeId;

    @NotNull(message = "សូមជ្រើសរើសឆ្នាំសិក្សា")
    private Long academicYearId;

    private Long branchId;

    private Long roomId;

    private Long homeroomTeacherId;

    @NotNull(message = "ចំណុះសិស្សក្នុងថ្នាក់មិនអាចទទេបានឡើយ")
    @Min(value = 1, message = "ចំណុះសិស្សក្នុងថ្នាក់ត្រូវតែធំជាង 0")
    private Integer capacity = 40;

    @NotBlank(message = "សូមជ្រើសរើសវេនសិក្សា")
    @Pattern(regexp = "^(MORNING|AFTERNOON|EVENING)$", message = "វេនសិក្សាត្រូវតែជា MORNING, AFTERNOON, ឬ EVENING")
    private String shift = "MORNING";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getHomeroomTeacherId() {
        return homeroomTeacherId;
    }

    public void setHomeroomTeacherId(Long homeroomTeacherId) {
        this.homeroomTeacherId = homeroomTeacherId;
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
}
