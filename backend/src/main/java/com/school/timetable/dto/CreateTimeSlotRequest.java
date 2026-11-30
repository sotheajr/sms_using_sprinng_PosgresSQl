package com.school.timetable.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO សម្រាប់ស្នើសុំបង្កើតម៉ោងសិក្សាថ្មី
 */
public class CreateTimeSlotRequest {

    @NotBlank(message = "ឈ្មោះម៉ោងសិក្សាមិនអាចទទេបានឡើយ")
    private String name;

    @NotBlank(message = "ម៉ោងចាប់ផ្តើមមិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9](:[0-5][0-9])?$", message = "ទម្រង់ម៉ោងចាប់ផ្តើមមិនត្រឹមត្រូវ (ឧ. 07:00 ឬ 07:00:00)")
    private String startTime;

    @NotBlank(message = "ម៉ោងបញ្ចប់មិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9](:[0-5][0-9])?$", message = "ទម្រង់ម៉ោងបញ្ចប់មិនត្រឹមត្រូវ (ឧ. 07:45 ឬ 07:45:00)")
    private String endTime;

    @NotBlank(message = "វេនសិក្សាមិនអាចទទេបានឡើយ")
    @Pattern(regexp = "^(MORNING|AFTERNOON|EVENING)$", message = "វេនសិក្សាត្រូវតែជា MORNING, AFTERNOON ឬ EVENING")
    private String shift = "MORNING";

    @NotNull(message = "ស្ថានភាពម៉ោងសម្រាកមិនអាចទទេបានឡើយ")
    private Integer isBreak = 0;

    @NotNull(message = "លំដាប់លំដោយមិនអាចទទេបានឡើយ")
    private Integer sortOrder = 1;

    private Long branchId;

    public CreateTimeSlotRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public Integer getIsBreak() {
        return isBreak;
    }

    public void setIsBreak(Integer isBreak) {
        this.isBreak = isBreak;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
