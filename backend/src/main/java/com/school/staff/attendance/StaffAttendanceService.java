package com.school.staff.attendance;

import com.school.calendar.SchoolEvent;
import com.school.calendar.SchoolEventRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.developer.SystemSettingRepository;
import com.school.institution.branch.Branch;
import com.school.institution.branch.BranchRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * សេវាកម្មគ្រប់គ្រងវត្តមានបុគ្គលិក និងការសុំច្បាប់ឈប់សម្រាក (Staff Attendance & Leave Service)
 */
@Service
public class StaffAttendanceService {

    private final StaffAttendanceRepository staffAttendanceRepository;
    private final StaffLeaveRepository staffLeaveRepository;
    private final StaffRepository staffRepository;
    private final BranchRepository branchRepository;
    private final SchoolEventRepository schoolEventRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final AuditLogService auditLogService;
    private final StaffAttendanceExcelService staffAttendanceExcelService;

    public StaffAttendanceService(
            StaffAttendanceRepository staffAttendanceRepository,
            StaffLeaveRepository staffLeaveRepository,
            StaffRepository staffRepository,
            BranchRepository branchRepository,
            SchoolEventRepository schoolEventRepository,
            SystemSettingRepository systemSettingRepository,
            AuditLogService auditLogService,
            StaffAttendanceExcelService staffAttendanceExcelService
    ) {
        this.staffAttendanceRepository = staffAttendanceRepository;
        this.staffLeaveRepository = staffLeaveRepository;
        this.staffRepository = staffRepository;
        this.branchRepository = branchRepository;
        this.schoolEventRepository = schoolEventRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.auditLogService = auditLogService;
        this.staffAttendanceExcelService = staffAttendanceExcelService;
    }

    /**
     * ១. ទាញយកតារាងចុះវត្តមានប្រចាំថ្ងៃ (Daily Attendance Board)
     */
    @Transactional(readOnly = true)
    public List<StaffDailyBoardItemDto> getDailyBoard(Long branchId, LocalDate date) {
        Long effectiveBranchId = branchId != null ? branchId : 1L;
        LocalDate effectiveDate = date != null ? date : LocalDate.now();

        // ពិនិត្យមើលថាតើថ្ងៃនោះជាថ្ងៃឈប់សម្រាក (HOLIDAY) ដែរឬទេ (Wired with Step 14)
        List<SchoolEvent> holidays = schoolEventRepository.findHolidaysBetweenDates(effectiveDate, effectiveDate);
        boolean isHoliday = !holidays.isEmpty();
        String holidayTitle = isHoliday ? holidays.get(0).getTitle() : null;

        // ពិនិត្យលក្ខខណ្ឌអាយុលើសពី ៣ ថ្ងៃ
        boolean isOlderThanThreeDays = ChronoUnit.DAYS.between(effectiveDate, LocalDate.now()) > 3;

        // ទាញយកបុគ្គលិកសកម្មទាំងអស់ក្នុងសាខា
        List<Staff> staffList = staffRepository.findAllByBranchIdAndStatusAndIsDeletedOrderByCodeAsc(effectiveBranchId, "ACTIVE", 0);

        // ទាញយកវត្តមានដែលមានស្រាប់ក្នុងថ្ងៃនោះ
        List<StaffAttendance> existingAttendances = staffAttendanceRepository
                .findAllByBranchIdAndAttendanceDateAndIsDeleted(effectiveBranchId, effectiveDate, 0);
        Map<Long, StaffAttendance> attendanceMap = existingAttendances.stream()
                .collect(Collectors.toMap(a -> a.getStaff().getId(), a -> a, (a, b) -> a));

        // ទាញយកច្បាប់ឈប់សម្រាកដែលបានអនុម័តក្នុងថ្ងៃនោះ
        List<StaffLeave> approvedLeaves = staffLeaveRepository.findApprovedLeavesOnDate(effectiveBranchId, effectiveDate);
        Map<Long, StaffLeave> leaveMap = approvedLeaves.stream()
                .collect(Collectors.toMap(l -> l.getStaff().getId(), l -> l, (a, b) -> a));

        List<StaffDailyBoardItemDto> dtoList = new ArrayList<>();

        for (Staff s : staffList) {
            StaffDailyBoardItemDto item = new StaffDailyBoardItemDto();
            item.setStaffId(s.getId());
            item.setStaffCode(s.getCode());
            item.setStaffNameKm(s.getNameKm());
            item.setStaffNameEn(s.getNameEn());
            item.setPosition(s.getPosition());
            item.setDepartment(s.getDepartment());
            item.setGender(s.getGender());
            item.setPhone(s.getPhone());
            item.setHoliday(isHoliday);
            item.setHolidayTitle(holidayTitle);
            item.setOlderThanThreeDays(isOlderThanThreeDays);

            StaffLeave approvedLeave = leaveMap.get(s.getId());
            if (approvedLeave != null) {
                item.setHasApprovedLeave(true);
                item.setLeaveReason("ច្បាប់ (" + approvedLeave.getLeaveType() + ")៖ " + (approvedLeave.getReason() != null ? approvedLeave.getReason() : ""));
            }

            StaffAttendance att = attendanceMap.get(s.getId());
            if (att != null) {
                item.setAttendanceId(att.getId());
                item.setStatus(att.getStatus());
                item.setCheckIn(att.getCheckIn());
                item.setCheckOut(att.getCheckOut());
                item.setNote(att.getNote());
            } else {
                // ប្រសិនបើពុំទាន់បានកត់ត្រា ហើយមានច្បាប់អនុម័ត -> កំណត់ LEAVE ដោយស្វ័យប្រវត្តិ
                if (approvedLeave != null) {
                    item.setStatus("LEAVE");
                    item.setNote(item.getLeaveReason());
                } else if (isHoliday) {
                    item.setStatus("LEAVE");
                    item.setNote(holidayTitle != null ? holidayTitle : "ថ្ងៃឈប់សម្រាកផ្លូវការ");
                } else {
                    item.setStatus("PRESENT");
                    item.setCheckIn("07:50");
                    item.setCheckOut("17:00");
                }
            }

            dtoList.add(item);
        }

        return dtoList;
    }

    /**
     * ២. រក្សាទុកវត្តមានប្រចាំថ្ងៃ (Save Daily Attendance)
     */
    @Transactional
    public List<StaffAttendanceDto> saveDailyAttendance(SaveDailyAttendanceRequest request, String performedBy, String clientIp) {
        Long branchId = request.getBranchId() != null ? request.getBranchId() : 1L;
        LocalDate date = request.getAttendanceDate() != null ? request.getAttendanceDate() : LocalDate.now();

        // ពិនិត្យវិធាន៖ Edits older than 3 days need SCHOOL_DIRECTOR and write an audit entry
        long daysBetween = ChronoUnit.DAYS.between(date, LocalDate.now());
        boolean isOlderThanThreeDays = daysBetween > 3;

        if (isOlderThanThreeDays && !isDirectorOrDeveloper()) {
            throw new BadRequestException("ការកែប្រែវត្តមានដែលមានអាយុលើសពី ៣ ថ្ងៃ ត្រូវបានអនុញ្ញាតសម្រាប់តែនាយកសាលា (School Director) ប៉ុណ្ណោះ!");
        }

        Branch branch = branchRepository.findByIdAndIsDeleted(branchId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("សាខា", String.valueOf(branchId)));

        // ម៉ោងចាប់ផ្តើមការងារដែលបានកំណត់ក្នុង System Setting (Default = 08:00)
        String configuredStartTime = getConfiguredStartTime();

        List<StaffAttendance> savedList = new ArrayList<>();

        for (StaffAttendanceRecordItem item : request.getRecords()) {
            if (item.getStaffId() == null) continue;

            Staff staff = staffRepository.findByIdAndIsDeleted(item.getStaffId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("បុគ្គលិក", String.valueOf(item.getStaffId())));

            String status = item.getStatus() != null ? item.getStatus().trim().toUpperCase() : "PRESENT";
            String checkIn = item.getCheckIn() != null ? item.getCheckIn().trim() : null;
            String checkOut = item.getCheckOut() != null ? item.getCheckOut().trim() : null;

            // វិធាន LATE: check_in លើសពីម៉ោងកំណត់
            if (checkIn != null && !checkIn.isEmpty()) {
                if (checkIn.compareTo(configuredStartTime) > 0 && "PRESENT".equals(status)) {
                    status = "LATE";
                }
            }

            StaffAttendance att = staffAttendanceRepository
                    .findByStaffIdAndAttendanceDateAndIsDeleted(staff.getId(), date, 0)
                    .orElse(new StaffAttendance());

            att.setStaff(staff);
            att.setAttendanceDate(date);
            att.setStatus(status);
            att.setCheckIn(checkIn);
            att.setCheckOut(checkOut);
            att.setNote(item.getNote());
            att.setRecordedBy(performedBy != null ? performedBy : "SYSTEM");
            att.setBranchId(branch.getId());
            att.setCreatedBy(performedBy != null ? performedBy : "SYSTEM");
            att.setUpdatedBy(performedBy != null ? performedBy : "SYSTEM");

            savedList.add(staffAttendanceRepository.save(att));
        }

        // ប្រសិនបើកែប្រែវត្តមានលើស ៣ ថ្ងៃ ត្រូវកត់ត្រាចូល AUDIT_LOG
        if (isOlderThanThreeDays) {
            String auditDetail = String.format("នាយកសាលាបានកែប្រែវត្តមានបុគ្គលិកដែលមានអាយុ %d ថ្ងៃ (កាលបរិច្ឆេទ %s) សរុប %d នាក់",
                    daysBetween, date.toString(), savedList.size());
            auditLogService.recordDirect(
                    null,
                    performedBy,
                    "UPDATE",
                    "STAFF_ATTENDANCE",
                    date.toString(),
                    auditDetail,
                    null,
                    "{\"date\":\"" + date + "\",\"recordsCount\":" + savedList.size() + "}",
                    clientIp,
                    null,
                    branchId
            );
        }

        return savedList.stream().map(StaffAttendanceDto::fromEntity).collect(Collectors.toList());
    }

    /**
     * ៣. បង្កើតសំណើសុំច្បាប់ឈប់សម្រាក (Create Staff Leave Request)
     */
    @Transactional
    public StaffLeaveDto createLeaveRequest(CreateStaffLeaveRequest request, String performedBy) {
        Staff staff = staffRepository.findByIdAndIsDeleted(request.getStaffId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("បុគ្គលិក", String.valueOf(request.getStaffId())));

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("ថ្ងៃចាប់ផ្តើមមិនអាចក្រោយថ្ងៃបញ្ចប់បានទេ");
        }

        StaffLeave leave = new StaffLeave();
        leave.setStaff(staff);
        leave.setLeaveType(request.getLeaveType().toUpperCase());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus("PENDING");
        leave.setBranchId(request.getBranchId() != null ? request.getBranchId() : staff.getBranchId());
        leave.setCreatedBy(performedBy);
        leave.setUpdatedBy(performedBy);

        StaffLeave saved = staffLeaveRepository.save(leave);
        return StaffLeaveDto.fromEntity(saved);
    }

    /**
     * ៤. អនុម័តច្បាប់ឈប់សម្រាក (Approve Leave Request)
     * វិធាន៖ an APPROVED leave automatically marks LEAVE on those dates (skipping HOLIDAYS)
     */
    @Transactional
    public StaffLeaveDto approveLeave(Long leaveId, String approver, String clientIp) {
        StaffLeave leave = staffLeaveRepository.findByIdAndIsDeleted(leaveId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("ច្បាប់ឈប់សម្រាក", String.valueOf(leaveId)));

        leave.setStatus("APPROVED");
        leave.setApprovedBy(approver);
        leave.setUpdatedBy(approver);
        StaffLeave saved = staffLeaveRepository.save(leave);

        // ចុះវត្តមាន LEAVE ស្វ័យប្រវត្តតាមកាលបរិច្ឆេទដែលបានអនុម័ត (រំលង HOLIDAY dates)
        LocalDate cur = leave.getStartDate();
        int markedCount = 0;

        while (!cur.isAfter(leave.getEndDate())) {
            // ពិនិត្យ hook ថ្ងៃបុណ្យ/ឈប់សម្រាក
            List<SchoolEvent> holidays = schoolEventRepository.findHolidaysBetweenDates(cur, cur);
            if (holidays.isEmpty()) {
                StaffAttendance att = staffAttendanceRepository
                        .findByStaffIdAndAttendanceDateAndIsDeleted(leave.getStaff().getId(), cur, 0)
                        .orElse(new StaffAttendance());

                att.setStaff(leave.getStaff());
                att.setAttendanceDate(cur);
                att.setStatus("LEAVE");
                att.setNote("ច្បាប់អនុម័ត (" + leave.getLeaveType() + ")៖ " + (leave.getReason() != null ? leave.getReason() : ""));
                att.setRecordedBy(approver != null ? approver : "SYSTEM");
                att.setBranchId(leave.getBranchId());
                att.setCreatedBy(approver != null ? approver : "SYSTEM");
                att.setUpdatedBy(approver != null ? approver : "SYSTEM");

                staffAttendanceRepository.save(att);
                markedCount++;
            }
            cur = cur.plusDays(1);
        }

        // កត់ត្រា Audit Log
        String auditDetail = String.format("អនុម័តច្បាប់ %s សម្រាប់ %s ចាប់ពី %s ដល់ %s (ចុះ LEAVE ស្វ័យប្រវត្ត %d ថ្ងៃ)",
                leave.getLeaveType(), leave.getStaff().getNameKm(), leave.getStartDate(), leave.getEndDate(), markedCount);
        auditLogService.recordDirect(
                null,
                approver,
                "APPROVE",
                "STAFF_LEAVE",
                String.valueOf(leave.getId()),
                auditDetail,
                "{\"status\":\"PENDING\"}",
                "{\"status\":\"APPROVED\",\"markedDates\":" + markedCount + "}",
                clientIp,
                null,
                leave.getBranchId()
        );

        return StaffLeaveDto.fromEntity(saved);
    }

    /**
     * ៥. បដិសេធច្បាប់ឈប់សម្រាក (Reject Leave Request)
     */
    @Transactional
    public StaffLeaveDto rejectLeave(Long leaveId, String approver) {
        StaffLeave leave = staffLeaveRepository.findByIdAndIsDeleted(leaveId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("ច្បាប់ឈប់សម្រាក", String.valueOf(leaveId)));

        leave.setStatus("REJECTED");
        leave.setApprovedBy(approver);
        leave.setUpdatedBy(approver);
        StaffLeave saved = staffLeaveRepository.save(leave);
        return StaffLeaveDto.fromEntity(saved);
    }

    /**
     * ៦. ទាញយកបញ្ជីច្បាប់ឈប់សម្រាក (Get Leave Requests)
     */
    @Transactional(readOnly = true)
    public List<StaffLeaveDto> getLeaveRequests(Long branchId, String status) {
        String filterStatus = (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status))
                ? status.trim().toUpperCase() : null;

        return staffLeaveRepository.findFilteredLeaves(branchId, filterStatus).stream()
                .map(StaffLeaveDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * ៧. របាយការណ៍សង្ខេបប្រចាំខែ (Monthly Attendance Summary)
     */
    @Transactional(readOnly = true)
    public List<StaffAttendanceMonthlySummaryDto> getMonthlySummary(Long branchId, int year, int month) {
        Long effectiveBranchId = branchId != null ? branchId : 1L;
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Staff> staffList = staffRepository.findAllByBranchIdAndStatusAndIsDeletedOrderByCodeAsc(effectiveBranchId, "ACTIVE", 0);
        List<StaffAttendance> attendances = staffAttendanceRepository.findMonthlyAttendance(effectiveBranchId, startDate, endDate);

        // Group attendance by staffId
        Map<Long, List<StaffAttendance>> attByStaff = attendances.stream()
                .collect(Collectors.groupingBy(a -> a.getStaff().getId()));

        List<StaffAttendanceMonthlySummaryDto> summaryList = new ArrayList<>();

        for (Staff s : staffList) {
            StaffAttendanceMonthlySummaryDto dto = new StaffAttendanceMonthlySummaryDto();
            dto.setStaffId(s.getId());
            dto.setStaffCode(s.getCode());
            dto.setStaffNameKm(s.getNameKm());
            dto.setStaffNameEn(s.getNameEn());
            dto.setPosition(s.getPosition());
            dto.setDepartment(s.getDepartment());

            List<StaffAttendance> staffAtts = attByStaff.getOrDefault(s.getId(), Collections.emptyList());

            int present = 0, late = 0, absent = 0, leave = 0, mission = 0;
            Map<String, String> dailyMap = new HashMap<>();

            for (StaffAttendance a : staffAtts) {
                dailyMap.put(a.getAttendanceDate().toString(), a.getStatus());
                switch (a.getStatus().toUpperCase()) {
                    case "PRESENT" -> present++;
                    case "LATE" -> late++;
                    case "ABSENT" -> absent++;
                    case "LEAVE" -> leave++;
                    case "MISSION" -> mission++;
                }
            }

            int totalRecorded = present + late + absent + leave + mission;
            double rate = totalRecorded > 0
                    ? ((double) (present + late + mission) / totalRecorded) * 100.0
                    : 100.0;

            dto.setTotalPresent(present);
            dto.setTotalLate(late);
            dto.setTotalAbsent(absent);
            dto.setTotalLeave(leave);
            dto.setTotalMission(mission);
            dto.setTotalRecordedDays(totalRecorded);
            dto.setAttendanceRatePercentage(Math.round(rate * 10.0) / 10.0);
            dto.setDailyStatus(dailyMap);

            summaryList.add(dto);
        }

        return summaryList;
    }

    /**
     * ៨. នាំចេញ Excel របាយការណ៍សង្ខេបប្រចាំខែ (Export Monthly Summary to Excel)
     */
    @Transactional(readOnly = true)
    public byte[] exportMonthlySummaryToExcel(Long branchId, int year, int month) {
        List<StaffAttendanceMonthlySummaryDto> summaries = getMonthlySummary(branchId, year, month);
        String branchName = branchRepository.findByIdAndIsDeleted(branchId != null ? branchId : 1L, 0)
                .map(Branch::getNameKm).orElse("សាខាទូទៅ");

        return staffAttendanceExcelService.exportMonthlyAttendanceToExcel(summaries, year, month, branchName);
    }

    /**
     * ៩. រាប់ចំនួនបុគ្គលិកដែលមានវត្តមានថ្ងៃនេះ (Today's Present Staff Count for Sidebar Badge)
     */
    @Transactional(readOnly = true)
    public long countTodayPresentStaff(Long branchId) {
        LocalDate today = LocalDate.now();
        if (branchId != null) {
            return staffAttendanceRepository.countTodayPresentStaffByBranch(branchId, today);
        }
        return staffAttendanceRepository.countTodayPresentStaff(today);
    }

    // Helper utilities
    private String getConfiguredStartTime() {
        return systemSettingRepository.findBySettingKeyAndIsDeleted("staff_work_start_time", 0)
                .map(s -> s.getSettingValue() != null ? s.getSettingValue().trim() : "08:00")
                .orElse("08:00");
    }

    private boolean isDirectorOrDeveloper() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream().anyMatch(a ->
                "ROLE_SCHOOL_DIRECTOR".equals(a.getAuthority()) ||
                "ROLE_DEVELOPER".equals(a.getAuthority()) ||
                "SCHOOL_DIRECTOR".equals(a.getAuthority()) ||
                "DEVELOPER".equals(a.getAuthority())
        );
    }
}
