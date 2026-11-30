package com.school.transport.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AssignStudentBusRequest {

    @NotNull(message = "សិស្សមិនអាចទទេឡើយ")
    private Long studentId;

    @NotNull(message = "ខ្សែរត់រថយន្តមិនអាចទទេឡើយ")
    private Long routeId;

    @NotNull(message = "ចំណតរថយន្តមិនអាចទទេឡើយ")
    private Long stopId;

    @NotNull(message = "កាលបរិច្ឆេទចាប់ផ្តើមមិនអាចទទេឡើយ")
    private LocalDate startDate;

    private LocalDate endDate;

    public AssignStudentBusRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public Long getStopId() {
        return stopId;
    }

    public void setStopId(Long stopId) {
        this.stopId = stopId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
