package com.school.attendance;

import com.school.attendance.dto.*;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Guardian;
import com.school.student.GuardianRepository;
import com.school.timetable.HolidayHookService;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងវត្តមានសិស្ស (Attendance Service)
 */
@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StaffRepository staffRepository;
    private final SysUserRepository sysUserRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final HolidayHookService holidayHookService;
    private final GuardianRepository guardianRepository;
    private final AuditLogService auditLogService;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository,
            SchoolClassRepository schoolClassRepository,
            StaffRepository staffRepository,
            SysUserRepository sysUserRepository,
            ClassSubjectTeacherRepository classSubjectTeacherRepository,
            TimetableEntryRepository timetableEntryRepository,
            HolidayHookService holidayHookService,
            GuardianRepository guardianRepository,
            AuditLogService auditLogService
    ) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.staffRepository = staffRepository;
        this.sysUserRepository = sysUserRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.holidayHookService = holidayHookService;
        this.guardianRepository = guardianRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកទិន្នន័យវត្តមានប្រចាំថ្ងៃសម្រាប់ថ្នាក់រៀនមួយ (Get Daily Attendance)
     */
    @Transactional(readOnly = true)
    public DailyAttendanceDto getDailyAttendance(Long classId, LocalDate date, String username, List<String> roles) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + classId));

        validateTeacherClassAccess(sc, username, roles);

        LocalDate attendanceDate = date != null ? date : LocalDate.now();
        boolean isLocked = isEditLocked(attendanceDate, roles);

        String holidayWarning = null;
        if (holidayHookService.isHolidayDate(attendanceDate)) {
            holidayWarning = holidayHookService.getHolidayNameForDate(attendanceDate)
                    .orElse("កាលបរិច្ឆេទនេះជាថ្ងៃឈប់សម្រាកបុណ្យជាតិ");
            isLocked = true;
        }

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);
        List<Attendance> existingAttendances = attendanceRepository.findAllByClassIdAndDate(classId, attendanceDate);

        Map<Long, Attendance> attendanceMap = existingAttendances.stream()
                .collect(Collectors.toMap(a -> a.getEnrollment().getId(), a -> a, (first, second) -> first));

        List<AttendanceItemDto> items = new ArrayList<>();
        int presentCount = 0;
        int absentCount = 0;
        int permissionCount = 0;
        int lateCount = 0;

        for (Enrollment enroll : enrollments) {
            Attendance att = attendanceMap.get(enroll.getId());

            AttendanceItemDto item = new AttendanceItemDto();
            item.setEnrollmentId(enroll.getId());
            item.setStudentId(enroll.getStudent().getId());
            item.setStudentCode(enroll.getStudent().getCode());
            item.setStudentNameKm(enroll.getStudent().getNameKm());
            item.setStudentNameEn(enroll.getStudent().getNameEn());
            item.setGender(enroll.getStudent().getGender());
            item.setPhoto(enroll.getStudent().getPhoto());

            if (att != null) {
                item.setAttendanceId(att.getId());
                item.setStatus(att.getStatus());
                item.setNote(att.getNote());
                item.setRecordedBy(att.getRecordedBy());

                switch (att.getStatus()) {
                    case "PRESENT" -> presentCount++;
                    case "ABSENT" -> absentCount++;
                    case "PERMISSION" -> permissionCount++;
                    case "LATE" -> lateCount++;
                }
            } else {
                item.setStatus("PRESENT"); // លំនាំដើមវត្តមាន
                presentCount++;
            }

            items.add(item);
        }

        int totalStudents = items.size();
        double pct = totalStudents > 0 ? Math.round(((double) (presentCount + lateCount) / totalStudents) * 1000.0) / 10.0 : 0.0;
        DailyAttendanceDto.AttendanceSummary summary = new DailyAttendanceDto.AttendanceSummary(
                totalStudents, presentCount, absentCount, permissionCount, lateCount, pct
        );

        DailyAttendanceDto result = new DailyAttendanceDto();
        result.setClassId(sc.getId());
        result.setClassName(sc.getName());
        result.setAttendanceDate(attendanceDate);
        result.setLocked(isLocked);
        result.setHolidayWarning(holidayWarning);
        result.setItems(items);
        result.setSummary(summary);

        return result;
    }

    /**
     * កត់ត្រា ឬធ្វើបច្ចុប្បន្នភាពវត្តមានប្រចាំថ្ងៃ (Save/Update Attendance)
     */
    @Transactional
    public DailyAttendanceDto saveAttendance(SaveAttendanceRequest request, String username, List<String> roles, String clientIp) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(request.getClassId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + request.getClassId()));

        // វិធាន ១៖ គ្រូម្នាក់អាចចុះវត្តមានបានតែក្នុងថ្នាក់របស់ខ្លួនប៉ុណ្ណោះ (Teacher class access check)
        validateTeacherClassAccess(sc, username, roles);

        // វិធាន ២៖ អនុញ្ញាតឱ្យកែប្រែវត្តមានត្រឹម ៣ ថ្ងៃ លើកលែងតែរដ្ឋបាលសិក្សា (3-day edit window)
        validateEditWindow(request.getAttendanceDate(), roles);

        // វិធាន ៣៖ ថ្ងៃឈប់សម្រាក (Holiday check) មិនអនុញ្ញាតឱ្យកត់ត្រាវត្តមានឡើយ
        if (holidayHookService.isHolidayDate(request.getAttendanceDate())) {
            String holidayName = holidayHookService.getHolidayNameForDate(request.getAttendanceDate())
                    .orElse("ថ្ងៃឈប់សម្រាកបុណ្យជាតិ");
            throw new BadRequestException("កាលបរិច្ឆេទ " + request.getAttendanceDate() + " ជាថ្ងៃឈប់សម្រាក (" + holidayName + ") មិនអនុញ្ញាតឱ្យកត់ត្រាវត្តមានឡើយ (ត្រូវបានរំលង)");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("មិនមានទិន្នន័យវត្តមានសិស្សសម្រាប់កត់ត្រាឡើយ");
        }

        int savedCount = 0;
        for (SaveAttendanceRequest.Item item : request.getItems()) {
            Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(item.getEnrollmentId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញការចុះឈ្មោះដែលមានលេខសម្គាល់ " + item.getEnrollmentId()));

            String status = item.getStatus() != null ? item.getStatus().trim().toUpperCase() : "PRESENT";
            if (!List.of("PRESENT", "ABSENT", "PERMISSION", "LATE").contains(status)) {
                throw new BadRequestException("ស្ថានភាពវត្តមានមិនត្រឹមត្រូវ៖ " + status);
            }

            Optional<Attendance> existingOpt = attendanceRepository
                    .findFirstByEnrollmentIdAndAttendanceDateAndIsDeleted(enrollment.getId(), request.getAttendanceDate(), 0);

            Attendance attendance;
            if (existingOpt.isPresent()) {
                attendance = existingOpt.get();
                attendance.setStatus(status);
                attendance.setNote(item.getNote() != null ? item.getNote().trim() : null);
                attendance.setRecordedBy(username);
            } else {
                attendance = new Attendance();
                attendance.setEnrollment(enrollment);
                attendance.setAttendanceDate(request.getAttendanceDate());
                attendance.setStatus(status);
                attendance.setNote(item.getNote() != null ? item.getNote().trim() : null);
                attendance.setRecordedBy(username);
                attendance.setBranchId(enrollment.getBranchId());
            }

            attendanceRepository.save(attendance);
            savedCount++;
        }

        auditLogService.record(
                "ATTENDANCE",
                "CLASS",
                String.valueOf(sc.getId()),
                "បានកត់ត្រាវត្តមានថ្នាក់ " + sc.getName() + " កាលបរិច្ឆេទ " + request.getAttendanceDate() + " (ចំនួន " + savedCount + " នាក់)",
                null,
                "Class: " + sc.getName() + ", Date: " + request.getAttendanceDate() + ", Students: " + savedCount,
                username,
                clientIp,
                sc.getBranchId()
        );

        return getDailyAttendance(sc.getId(), request.getAttendanceDate(), username, roles);
    }

    /**
     * របាយការណ៍សរុបវត្តមានប្រចាំខែតាមថ្នាក់ (Monthly Attendance Summary)
     */
    @Transactional(readOnly = true)
    public MonthlySummaryDto getMonthlySummary(Long classId, int year, int month) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + classId));

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        int totalDaysInMonth = endDate.getDayOfMonth();

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);
        List<Attendance> monthlyAttendances = attendanceRepository.findAllByClassIdAndDateRange(classId, startDate, endDate);

        // ចំនួនថ្ងៃដែលបានកត់ត្រាវត្តមានក្នុងខែ (Recorded School Days)
        long recordedDays = monthlyAttendances.stream()
                .map(Attendance::getAttendanceDate)
                .distinct()
                .count();

        // ដាក់ជាក្រុមតាម Enrollment ID
        Map<Long, List<Attendance>> studentAttendanceMap = monthlyAttendances.stream()
                .collect(Collectors.groupingBy(a -> a.getEnrollment().getId()));

        List<MonthlySummaryDto.StudentMonthlySummaryDto> studentSummaries = new ArrayList<>();

        for (Enrollment enroll : enrollments) {
            List<Attendance> records = studentAttendanceMap.getOrDefault(enroll.getId(), Collections.emptyList());

            int presentCount = 0;
            int absentCount = 0;
            int permissionCount = 0;
            int lateCount = 0;
            Map<Integer, String> dailyStatusMap = new HashMap<>();

            for (Attendance att : records) {
                int day = att.getAttendanceDate().getDayOfMonth();
                dailyStatusMap.put(day, att.getStatus());

                switch (att.getStatus()) {
                    case "PRESENT" -> presentCount++;
                    case "ABSENT" -> absentCount++;
                    case "PERMISSION" -> permissionCount++;
                    case "LATE" -> lateCount++;
                }
            }

            int totalRecorded = presentCount + absentCount + permissionCount + lateCount;
            double pct = totalRecorded > 0
                    ? Math.round(((double) (presentCount + lateCount) / totalRecorded) * 1000.0) / 10.0
                    : 0.0;

            MonthlySummaryDto.StudentMonthlySummaryDto sSummary = new MonthlySummaryDto.StudentMonthlySummaryDto();
            sSummary.setEnrollmentId(enroll.getId());
            sSummary.setStudentId(enroll.getStudent().getId());
            sSummary.setStudentCode(enroll.getStudent().getCode());
            sSummary.setStudentNameKm(enroll.getStudent().getNameKm());
            sSummary.setStudentNameEn(enroll.getStudent().getNameEn());
            sSummary.setGender(enroll.getStudent().getGender());
            sSummary.setPresentCount(presentCount);
            sSummary.setAbsentCount(absentCount);
            sSummary.setPermissionCount(permissionCount);
            sSummary.setLateCount(lateCount);
            sSummary.setTotalDays(totalRecorded);
            sSummary.setAttendancePercentage(pct);
            sSummary.setDailyStatusMap(dailyStatusMap);

            studentSummaries.add(sSummary);
        }

        MonthlySummaryDto summary = new MonthlySummaryDto();
        summary.setClassId(sc.getId());
        summary.setClassName(sc.getName());
        summary.setAcademicYearName(sc.getAcademicYear() != null ? sc.getAcademicYear().getName() : "");
        summary.setYear(year);
        summary.setMonth(month);
        summary.setTotalDaysInMonth(totalDaysInMonth);
        summary.setRecordedSchoolDays((int) recordedDays);
        summary.setStudents(studentSummaries);

        return summary;
    }

    /**
     * បញ្ជីសិស្សអវត្តមាន (Absent List - Filter by Date Range or Class)
     */
    @Transactional(readOnly = true)
    public List<AbsentStudentDto> getAbsentList(LocalDate startDate, LocalDate endDate, Long classId) {
        LocalDate start = startDate != null ? startDate : LocalDate.now();
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        List<Attendance> records = attendanceRepository.findAbsentRecords(
                start, end, classId, List.of("ABSENT", "PERMISSION", "LATE")
        );

        List<AbsentStudentDto> list = new ArrayList<>();
        for (Attendance a : records) {
            AbsentStudentDto dto = new AbsentStudentDto();
            dto.setAttendanceId(a.getId());
            dto.setEnrollmentId(a.getEnrollment().getId());
            dto.setStudentId(a.getEnrollment().getStudent().getId());
            dto.setStudentCode(a.getEnrollment().getStudent().getCode());
            dto.setStudentNameKm(a.getEnrollment().getStudent().getNameKm());
            dto.setStudentNameEn(a.getEnrollment().getStudent().getNameEn());
            dto.setGender(a.getEnrollment().getStudent().getGender());
            dto.setClassId(a.getEnrollment().getSchoolClass().getId());
            dto.setClassName(a.getEnrollment().getSchoolClass().getName());
            dto.setAttendanceDate(a.getAttendanceDate());
            dto.setStatus(a.getStatus());
            dto.setNote(a.getNote());

            // Primary Guardian info
            Optional<Guardian> guardian = guardianRepository
                    .findFirstByStudentIdAndIsPrimaryAndIsDeleted(a.getEnrollment().getStudent().getId(), 1, 0);
            if (guardian.isPresent()) {
                dto.setGuardianName(guardian.get().getName());
                dto.setGuardianPhone(guardian.get().getPhone());
            }

            list.add(dto);
        }

        return list;
    }

    /**
     * នាំចេញរបាយការណ៍សរុបវត្តមានប្រចាំខែជាឯកសារ Excel (Export Monthly Summary to Excel)
     */
    @Transactional(readOnly = true)
    public byte[] exportMonthlyToExcel(Long classId, int year, int month) {
        MonthlySummaryDto summary = getMonthlySummary(classId, year, month);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("វត្តមានខែ " + month + "-" + year);

            // Title Style
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);

            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Header Style
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle borderStyle = workbook.createCellStyle();
            borderStyle.setBorderBottom(BorderStyle.THIN);
            borderStyle.setBorderTop(BorderStyle.THIN);
            borderStyle.setBorderLeft(BorderStyle.THIN);
            borderStyle.setBorderRight(BorderStyle.THIN);

            // Title Row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("របាយការណ៍វត្តមានសិស្សប្រចាំខែ " + month + "/" + year + " - ថ្នាក់ " + summary.getClassName());
            titleCell.setCellStyle(titleStyle);

            // Column Headers
            List<String> headers = new ArrayList<>();
            headers.add("ល.រ");
            headers.add("អត្តលេខ");
            headers.add("ឈ្មោះសិស្ស");
            headers.add("ភេទ");

            for (int d = 1; d <= summary.getTotalDaysInMonth(); d++) {
                headers.add(String.valueOf(d));
            }

            headers.add("វត្តមាន (P)");
            headers.add("អវត្តមាន (A)");
            headers.add("ច្បាប់ (Perm)");
            headers.add("យឺត (L)");
            headers.add("ភាគរយ (%)");

            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            // Student Data Rows
            int rowIdx = 3;
            for (int sIdx = 0; sIdx < summary.getStudents().size(); sIdx++) {
                MonthlySummaryDto.StudentMonthlySummaryDto s = summary.getStudents().get(sIdx);
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(sIdx + 1);
                row.createCell(1).setCellValue(s.getStudentCode());
                row.createCell(2).setCellValue(s.getStudentNameKm());
                row.createCell(3).setCellValue("MALE".equalsIgnoreCase(s.getGender()) ? "ប្រុស" : "ស្រី");

                int col = 4;
                for (int d = 1; d <= summary.getTotalDaysInMonth(); d++) {
                    String st = s.getDailyStatusMap().getOrDefault(d, "");
                    Cell dayCell = row.createCell(col++);
                    String symbol = switch (st) {
                        case "PRESENT" -> "P";
                        case "ABSENT" -> "A";
                        case "PERMISSION" -> "C";
                        case "LATE" -> "L";
                        default -> "";
                    };
                    dayCell.setCellValue(symbol);
                    dayCell.setCellStyle(borderStyle);
                }

                row.createCell(col++).setCellValue(s.getPresentCount());
                row.createCell(col++).setCellValue(s.getAbsentCount());
                row.createCell(col++).setCellValue(s.getPermissionCount());
                row.createCell(col++).setCellValue(s.getLateCount());
                row.createCell(col++).setCellValue(s.getAttendancePercentage() + "%");
            }

            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("មានបញ្ហាក្នុងការបង្កើតឯកសារ Excel វត្តមាន៖ " + e.getMessage(), e);
        }
    }

    /**
     * គណនាភាគរយវត្តមានសរុបថ្ងៃនេះសម្រាប់ Sidebar Badge (Today's Attendance % as real number)
     */
    @Transactional(readOnly = true)
    public long getTodayAttendancePercentage() {
        LocalDate today = LocalDate.now();
        long totalToday = attendanceRepository.countByAttendanceDateAndIsDeleted(today, 0);
        if (totalToday == 0) {
            return 0L;
        }

        long presentToday = attendanceRepository
                .countByAttendanceDateAndStatusInAndIsDeleted(today, List.of("PRESENT", "LATE"), 0);

        return Math.round(((double) presentToday / totalToday) * 100);
    }

    /**
     * វិធាន ១៖ ផ្ទៀងផ្ទាត់សិទ្ធិរបស់គ្រូបង្រៀនលើថ្នាក់រៀន
     * គ្រូម្នាក់អាចចុះវត្តមានបានលុះត្រាតែជា គ្រូបន្ទុកថ្នាក់ (Homeroom) ឬគ្រូបង្រៀនក្នុងកាលវិភាគ/មុខវិជ្ជានៃថ្នាក់នោះ
     */
    public void validateTeacherClassAccess(SchoolClass sc, String username, List<String> roles) {
        if (roles != null && roles.stream().anyMatch(r ->
                r.contains("DEVELOPER") || r.contains("SCHOOL_DIRECTOR") || r.contains("ACADEMIC_ADMIN") || r.contains("ACADEMIC_OFFICER"))) {
            return; // អ្នកគ្រប់គ្រងមានសិទ្ធិគ្រប់ថ្នាក់
        }

        // រកព័ត៌មានបុគ្គលិកគ្រូបង្រៀនតាម username
        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(username, 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញគណនីអ្នកប្រើប្រាស់ '" + username + "' ឡើយ"));

        Staff staff = staffRepository.findBySysUserIdAndIsDeleted(user.getId(), 0)
                .orElseGet(() -> {
                    if (user.getPhoneNumber() != null && !user.getPhoneNumber().isBlank()) {
                        return staffRepository.findAll().stream()
                                .filter(s -> s.getIsDeleted() == 0 && user.getPhoneNumber().equals(s.getPhone()))
                                .findFirst().orElse(null);
                    }
                    return null;
                });

        if (staff == null) {
            throw new BadRequestException("គណនី '" + username + "' មិនទាន់ត្រូវបានភ្ជាប់ទៅនឹងព័ត៌មានគ្រូបង្រៀន (Staff) ណាមួយឡើយ!");
        }

        boolean isHomeroom = sc.getHomeroomTeacher() != null && sc.getHomeroomTeacher().getId().equals(staff.getId());
        boolean isSubjectTeacher = classSubjectTeacherRepository.existsBySchoolClassIdAndTeacherIdAndIsDeleted(sc.getId(), staff.getId(), 0);
        boolean isTimetableTeacher = timetableEntryRepository.existsBySchoolClassIdAndTeacherIdAndIsDeleted(sc.getId(), staff.getId(), 0);

        if (!isHomeroom && !isSubjectTeacher && !isTimetableTeacher) {
            throw new BadRequestException("លោកគ្រូ/អ្នកគ្រូ '" + staff.getNameKm() + "' មិនមានសិទ្ធិកត់ត្រាវត្តមានសម្រាប់ថ្នាក់ '"
                    + sc.getName() + "' នេះទេ (មិនមែនជាគ្រូបន្ទុកថ្នាក់ ឬគ្រូបង្រៀនក្នុងកាលវិភាគនៃថ្នាក់នេះឡើយ)!");
        }
    }

    /**
     * វិធាន ២៖ ផ្ទៀងផ្ទាត់កាលបរិច្ឆេទកែប្រែ (3-Day Edit Window)
     * អនុញ្ញាតឱ្យកែប្រែវត្តមានត្រឹម ៣ ថ្ងៃ លើកលែងតែរដ្ឋបាលសិក្សា
     */
    public void validateEditWindow(LocalDate attendanceDate, List<String> roles) {
        if (roles != null && roles.stream().anyMatch(r ->
                r.contains("DEVELOPER") || r.contains("SCHOOL_DIRECTOR") || r.contains("ACADEMIC_ADMIN") || r.contains("ACADEMIC_OFFICER"))) {
            return; // Admin អាចកែប្រែបានគ្រប់ពេល
        }

        LocalDate today = LocalDate.now();
        if (attendanceDate.isAfter(today)) {
            throw new BadRequestException("មិនអាចកត់ត្រាវត្តមានសម្រាប់កាលបរិច្ឆេទអនាគតបានឡើយ!");
        }

        long days = ChronoUnit.DAYS.between(attendanceDate, today);
        if (days > 3) {
            throw new BadRequestException("មិនអាចកែប្រែវត្តមានដែលលើសពី ៣ ថ្ងៃបានឡើយ (កាលបរិច្ឆេទ៖ "
                    + attendanceDate + " / លើស " + days + " ថ្ងៃ) លើកលែងតែរដ្ឋបាលសិក្សា!");
        }
    }

    private boolean isEditLocked(LocalDate attendanceDate, List<String> roles) {
        if (roles != null && roles.stream().anyMatch(r ->
                r.contains("DEVELOPER") || r.contains("SCHOOL_DIRECTOR") || r.contains("ACADEMIC_ADMIN") || r.contains("ACADEMIC_OFFICER"))) {
            return false;
        }
        return ChronoUnit.DAYS.between(attendanceDate, LocalDate.now()) > 3;
    }
}
