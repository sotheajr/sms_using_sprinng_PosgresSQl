package com.school.transport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateBusStopRequest {

    @NotBlank(message = "ឈ្មោះចំណតរថយន្តក្រុងមិនអាចទទេឡើយ")
    private String name;

    @NotNull(message = "លំដាប់លំដោយចំណតមិនអាចទទេឡើយ")
    private Integer sortOrder = 1;

    private String pickupTime;
    private String dropoffTime;

    public CreateBusStopRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    public String getDropoffTime() {
        return dropoffTime;
    }

    public void setDropoffTime(String dropoffTime) {
        this.dropoffTime = dropoffTime;
    }
}
