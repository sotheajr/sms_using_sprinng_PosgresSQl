package com.school.dashboard;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExecutiveDashboardDto {

    private long totalStudents;
    private long totalStaff;
    private long totalClasses;
    private double todayAttendancePercentage;
    private long todayPresentCount;
    private long todayAbsentCount;
    private long todayLateCount;

    private BigDecimal thisMonthIncome = BigDecimal.ZERO;
    private BigDecimal thisMonthExpense = BigDecimal.ZERO;
    private BigDecimal thisMonthNetProfit = BigDecimal.ZERO;

    private BigDecimal unpaidInvoiceAmount = BigDecimal.ZERO;
    private long unpaidInvoiceCount;

    private List<LevelStudentDistributionDto> studentsPerLevel = new ArrayList<>();
    private List<DashboardHonorRollDto> honorRollHighlights = new ArrayList<>();
    private List<DashboardEventDto> upcomingEvents = new ArrayList<>();

    public ExecutiveDashboardDto() {}

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalStaff() {
        return totalStaff;
    }

    public void setTotalStaff(long totalStaff) {
        this.totalStaff = totalStaff;
    }

    public long getTotalClasses() {
        return totalClasses;
    }

    public void setTotalClasses(long totalClasses) {
        this.totalClasses = totalClasses;
    }

    public double getTodayAttendancePercentage() {
        return todayAttendancePercentage;
    }

    public void setTodayAttendancePercentage(double todayAttendancePercentage) {
        this.todayAttendancePercentage = todayAttendancePercentage;
    }

    public long getTodayPresentCount() {
        return todayPresentCount;
    }

    public void setTodayPresentCount(long todayPresentCount) {
        this.todayPresentCount = todayPresentCount;
    }

    public long getTodayAbsentCount() {
        return todayAbsentCount;
    }

    public void setTodayAbsentCount(long todayAbsentCount) {
        this.todayAbsentCount = todayAbsentCount;
    }

    public long getTodayLateCount() {
        return todayLateCount;
    }

    public void setTodayLateCount(long todayLateCount) {
        this.todayLateCount = todayLateCount;
    }

    public BigDecimal getThisMonthIncome() {
        return thisMonthIncome;
    }

    public void setThisMonthIncome(BigDecimal thisMonthIncome) {
        this.thisMonthIncome = thisMonthIncome;
    }

    public BigDecimal getThisMonthExpense() {
        return thisMonthExpense;
    }

    public void setThisMonthExpense(BigDecimal thisMonthExpense) {
        this.thisMonthExpense = thisMonthExpense;
    }

    public BigDecimal getThisMonthNetProfit() {
        return thisMonthNetProfit;
    }

    public void setThisMonthNetProfit(BigDecimal thisMonthNetProfit) {
        this.thisMonthNetProfit = thisMonthNetProfit;
    }

    public BigDecimal getUnpaidInvoiceAmount() {
        return unpaidInvoiceAmount;
    }

    public void setUnpaidInvoiceAmount(BigDecimal unpaidInvoiceAmount) {
        this.unpaidInvoiceAmount = unpaidInvoiceAmount;
    }

    public long getUnpaidInvoiceCount() {
        return unpaidInvoiceCount;
    }

    public void setUnpaidInvoiceCount(long unpaidInvoiceCount) {
        this.unpaidInvoiceCount = unpaidInvoiceCount;
    }

    public List<LevelStudentDistributionDto> getStudentsPerLevel() {
        return studentsPerLevel;
    }

    public void setStudentsPerLevel(List<LevelStudentDistributionDto> studentsPerLevel) {
        this.studentsPerLevel = studentsPerLevel;
    }

    public List<DashboardHonorRollDto> getHonorRollHighlights() {
        return honorRollHighlights;
    }

    public void setHonorRollHighlights(List<DashboardHonorRollDto> honorRollHighlights) {
        this.honorRollHighlights = honorRollHighlights;
    }

    public List<DashboardEventDto> getUpcomingEvents() {
        return upcomingEvents;
    }

    public void setUpcomingEvents(List<DashboardEventDto> upcomingEvents) {
        this.upcomingEvents = upcomingEvents;
    }
}
