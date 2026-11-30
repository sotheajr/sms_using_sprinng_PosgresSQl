package com.school.transport.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BusRouteDto {
    private Long id;
    private String name;
    private String vehiclePlate;
    private Long driverStaffId;
    private String driverNameKm;
    private String driverPhone;
    private Integer capacity;
    private Integer assignedCount;
    private Integer remainingSeats;
    private BigDecimal monthlyFee;
    private Integer isActive;
    private List<BusStopDto> stops = new ArrayList<>();

    public BusRouteDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDriverNameKm() {
        return driverNameKm;
    }

    public void setDriverNameKm(String driverNameKm) {
        this.driverNameKm = driverNameKm;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getAssignedCount() {
        return assignedCount;
    }

    public void setAssignedCount(Integer assignedCount) {
        this.assignedCount = assignedCount;
    }

    public Integer getRemainingSeats() {
        return remainingSeats;
    }

    public void setRemainingSeats(Integer remainingSeats) {
        this.remainingSeats = remainingSeats;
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

    public List<BusStopDto> getStops() {
        return stops;
    }

    public void setStops(List<BusStopDto> stops) {
        this.stops = stops;
    }
}
