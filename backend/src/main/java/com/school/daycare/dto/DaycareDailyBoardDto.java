package com.school.daycare.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DaycareDailyBoardDto {
    private LocalDate logDate;
    private int totalEnrolled = 0;
    private int checkedInCount = 0;
    private int checkedOutCount = 0;
    private List<DaycareLogDto> records = new ArrayList<>();

    public DaycareDailyBoardDto() {
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
    }

    public int getTotalEnrolled() {
        return totalEnrolled;
    }

    public void setTotalEnrolled(int totalEnrolled) {
        this.totalEnrolled = totalEnrolled;
    }

    public int getCheckedInCount() {
        return checkedInCount;
    }

    public void setCheckedInCount(int checkedInCount) {
        this.checkedInCount = checkedInCount;
    }

    public int getCheckedOutCount() {
        return checkedOutCount;
    }

    public void setCheckedOutCount(int checkedOutCount) {
        this.checkedOutCount = checkedOutCount;
    }

    public List<DaycareLogDto> getRecords() {
        return records;
    }

    public void setRecords(List<DaycareLogDto> records) {
        this.records = records;
    }
}
