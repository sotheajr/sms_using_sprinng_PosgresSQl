package com.school.transport.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class BulkAssignBusRequest {

    @NotEmpty(message = "សូមជ្រើសរើសសិស្សយ៉ាងហោចម្នាក់")
    private List<Long> studentIds;

    @NotNull(message = "ខ្សែរត់រថយន្តមិនអាចទទេឡើយ")
    private Long routeId;

    @NotNull(message = "ចំណតរថយន្តមិនអាចទទេឡើយ")
    private Long stopId;

    @NotNull(message = "កាលបរិច្ឆេទចាប់ផ្តើមមិនអាចទទេឡើយ")
    private LocalDate startDate;

    private LocalDate endDate;

    public BulkAssignBusRequest() {
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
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
