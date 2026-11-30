package com.school.transport.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CreateBusRouteRequest {

    @NotBlank(message = "ឈ្មោះខ្សែរត់រថយន្តក្រុងមិនអាចទទេឡើយ")
    private String name;

    @NotBlank(message = "ស្លាកលេខរថយន្តមិនអាចទទេឡើយ")
    private String vehiclePlate;

    @NotNull(message = "អ្នកបើកបរមិនអាចទទេឡើយ")
    private Long driverStaffId;

    @NotNull(message = "ចំណុះរថយន្តមិនអាចទទេឡើយ")
    @Min(value = 1, message = "ចំណុះរថយន្តត្រូវតែធំជាង 0")
    private Integer capacity;

    @NotNull(message = "តម្លៃសេវាប្រចាំខែមិនអាចទទេឡើយ")
    @Min(value = 0, message = "តម្លៃសេវាប្រចាំខែត្រូវតែធំជាង ឬស្មើ 0")
    private BigDecimal monthlyFee = BigDecimal.ZERO;

    private Integer isActive = 1;

    private List<CreateBusStopRequest> stops = new ArrayList<>();

    public CreateBusRouteRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }

    public Long getDriverStaffId() {
        return driverStaffId;
    }

    public void setDriverStaffId(Long driverStaffId) {
        this.driverStaffId = driverStaffId;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public List<CreateBusStopRequest> getStops() {
        return stops;
    }

    public void setStops(List<CreateBusStopRequest> stops) {
        this.stops = stops;
    }
}
