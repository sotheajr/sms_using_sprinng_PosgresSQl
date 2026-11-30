package com.school.timetable;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * Entity តំណាងឱ្យតារាងម៉ោងសិក្សា (TIME_SLOT)
 */
@Entity
@Table(name = "TIME_SLOT")
public class TimeSlot extends BaseEntity {

    @Nationalized
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "start_time", nullable = false, length = 8)
    private String startTime;

    @Column(name = "end_time", nullable = false, length = 8)
    private String endTime;

    @Column(name = "shift", nullable = false, length = 20)
    private String shift = "MORNING";

    @Column(name = "is_break", nullable = false)
    private Integer isBreak = 0;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 1;

    public TimeSlot() {}

    public TimeSlot(String name, String startTime, String endTime, String shift, Integer isBreak, Integer sortOrder) {
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.shift = shift;
        this.isBreak = isBreak != null ? isBreak : 0;
        this.sortOrder = sortOrder != null ? sortOrder : 1;
    }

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
}
