package com.school.timetable.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DTO សម្រាប់ផ្តល់ទិន្នន័យក្រឡាកាលវិភាគប្រចាំសប្តាហ៍ (Weekly Grid)
 */
public class TimetableGridDto {
    private String title;
    private String targetType; // CLASS, TEACHER, ROOM
    private Long targetId;
    private String targetName;
    private Long academicYearId;
    private String academicYearName;
    private String shift;

    private List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");
    private List<TimeSlotDto> timeSlots = new ArrayList<>();
    private List<TimetableEntryDto> entries = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();
    private Map<String, String> holidayInfo = new HashMap<>();

    public TimetableGridDto() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public List<String> getDays() {
        return days;
    }

    public void setDays(List<String> days) {
        this.days = days;
    }

    public List<TimeSlotDto> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlotDto> timeSlots) {
        this.timeSlots = timeSlots;
    }

    public List<TimetableEntryDto> getEntries() {
        return entries;
    }

    public void setEntries(List<TimetableEntryDto> entries) {
        this.entries = entries;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public Map<String, String> getHolidayInfo() {
        return holidayInfo;
    }

    public void setHolidayInfo(Map<String, String> holidayInfo) {
        this.holidayInfo = holidayInfo;
    }
}
