package com.school.dashboard;

import com.school.attendance.Attendance;
import com.school.attendance.AttendanceRepository;
import com.school.calendar.SchoolEvent;
import com.school.calendar.SchoolEventRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacher;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.finance.*;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.EduLevel;
import com.school.institution.level.EduLevelRepository;
import com.school.pos.PosSale;
import com.school.pos.PosSaleRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.timetable.TimetableEntry;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AttendanceRepository attendanceRepository;
    private final PaymentRepository paymentRepository;
    private final PosSaleRepository posSaleRepository;
    private final ExpenseRepository expenseRepository;
    private final InvoiceRepository invoiceRepository;
    private final EduLevelRepository eduLevelRepository;
    private final SchoolEventRepository schoolEventRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;
    private final SysUserRepository sysUserRepository;
    private final AcademicYearRepository academicYearRepository;

    // Short-lived Cache (30 seconds TTL)
    private static class CacheEntry<T> {
        final T data;
        final long expiresAt;

        CacheEntry(T data, long ttlMillis) {
            this.data = data;
            this.expiresAt = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    private final Map<String, CacheEntry<ExecutiveDashboardDto>> executiveCache = new ConcurrentHashMap<>();

    public DashboardService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            StaffRepository staffRepository,
            SchoolClassRepository schoolClassRepository,
            AttendanceRepository attendanceRepository,
            PaymentRepository paymentRepository,
            PosSaleRepository posSaleRepository,
            ExpenseRepository expenseRepository,
            InvoiceRepository invoiceRepository,
            EduLevelRepository eduLevelRepository,
            SchoolEventRepository schoolEventRepository,
            ResultSummaryRepository resultSummaryRepository,
            TimetableEntryRepository timetableEntryRepository,
            ClassSubjectTeacherRepository classSubjectTeacherRepository,
            SysUserRepository sysUserRepository,
            AcademicYearRepository academicYearRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.staffRepository = staffRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.attendanceRepository = attendanceRepository;
        this.paymentRepository = paymentRepository;
        this.posSaleRepository = posSaleRepository;
        this.expenseRepository = expenseRepository;
        this.invoiceRepository = invoiceRepository;
        this.eduLevelRepository = eduLevelRepository;
        this.schoolEventRepository = schoolEventRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
        this.sysUserRepository = sysUserRepository;
        this.academicYearRepository = academicYearRepository;
    }

    /**
     * Executive Dashboard: ទិន្នន័យរួមសម្រាប់ SCHOOL_DIRECTOR, DEVELOPER, ACADEMIC_ADMIN
     */
    @Transactional(readOnly = true)
    public ExecutiveDashboardDto getExecutiveDashboard(Long branchId, Long academicYearId) {
        Long branch = branchId != null ? branchId : 1L;
        Long yearId = resolveAcademicYearId(academicYearId);

        String cacheKey = "exec_" + branch + "_" + yearId;
        CacheEntry<ExecutiveDashboardDto> cached = executiveCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.data;
        }

        ExecutiveDashboardDto dto = new ExecutiveDashboardDto();

        // 1. Totals
        long totalStudents = enrollmentRepository.countByAcademicYearIdAndStatusAndIsDeleted(yearId, "ACTIVE", 0);
        if (totalStudents == 0) {
            totalStudents = studentRepository.countByIsDeleted(0);
        }
        dto.setTotalStudents(totalStudents);

        long totalStaff = staffRepository.countByIsDeletedAndStatus(0, "ACTIVE");
        dto.setTotalStaff(totalStaff);

        long totalClasses = schoolClassRepository.countByAcademicYearIdAndIsDeleted(yearId, 0);
        if (totalClasses == 0) {
            totalClasses = schoolClassRepository.countByIsDeleted(0);
        }
        dto.setTotalClasses(totalClasses);

        // 2. Today's Attendance %
        LocalDate today = LocalDate.now();
        List<Attendance> todayAttendances = attendanceRepository.findAllByAttendanceDateAndIsDeleted(today, 0);
        long presentCount = 0;
        long lateCount = 0;
        long absentCount = 0;

        for (Attendance a : todayAttendances) {
            if ("PRESENT".equalsIgnoreCase(a.getStatus())) presentCount++;
            else if ("LATE".equalsIgnoreCase(a.getStatus())) lateCount++;
            else if ("ABSENT".equalsIgnoreCase(a.getStatus())) absentCount++;
        }

        dto.setTodayPresentCount(presentCount);
        dto.setTodayLateCount(lateCount);
        dto.setTodayAbsentCount(absentCount);

        long totalRecorded = todayAttendances.size();
        if (totalRecorded > 0) {
            double pct = ((double) (presentCount + lateCount) / totalRecorded) * 100.0;
            dto.setTodayAttendancePercentage(Math.round(pct * 10.0) / 10.0);
        } else {
            dto.setTodayAttendancePercentage(0.0);
        }

        // 3. This Month Income vs Expense
        LocalDate startOfMonthDate = today.withDayOfMonth(1);
        LocalDate endOfMonthDate = today.withDayOfMonth(today.lengthOfMonth());
        LocalDateTime startOfMonthTime = startOfMonthDate.atStartOfDay();
        LocalDateTime endOfMonthTime = endOfMonthDate.atTime(LocalTime.MAX);

        // Income: Payments + POS Sales
        BigDecimal paymentSum = BigDecimal.ZERO;
        List<Payment> monthPayments = paymentRepository.findPaymentsBetween(startOfMonthTime, endOfMonthTime);
        for (Payment p : monthPayments) {
            if (p.getAmount() != null) paymentSum = paymentSum.add(p.getAmount());
        }

        BigDecimal posSaleSum = BigDecimal.ZERO;
        List<PosSale> monthSales = posSaleRepository.findCompletedSalesBetween(branch, startOfMonthTime, endOfMonthTime);
        for (PosSale s : monthSales) {
            if (s.getPaid() != null) posSaleSum = posSaleSum.add(s.getPaid());
        }

        BigDecimal totalIncome = paymentSum.add(posSaleSum);
        dto.setThisMonthIncome(totalIncome);

        // Expense
        BigDecimal expenseSum = BigDecimal.ZERO;
        List<Expense> monthExpenses = expenseRepository.findExpensesBetween(branch, startOfMonthDate, endOfMonthDate);
        for (Expense e : monthExpenses) {
            if (e.getAmount() != null) expenseSum = expenseSum.add(e.getAmount());
        }
        dto.setThisMonthExpense(expenseSum);
        dto.setThisMonthNetProfit(totalIncome.subtract(expenseSum));

        // 4. Unpaid Invoices
        List<Invoice> unpaidInvoices = invoiceRepository.findByStatusInAndIsDeleted(List.of("UNPAID", "PARTIAL"), 0);
        BigDecimal unpaidTotal = BigDecimal.ZERO;
        for (Invoice inv : unpaidInvoices) {
            BigDecimal balance = inv.getBalanceAmount() != null ? inv.getBalanceAmount() :
                    (inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO);
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                unpaidTotal = unpaidTotal.add(balance);
            }
        }
        dto.setUnpaidInvoiceAmount(unpaidTotal);
        dto.setUnpaidInvoiceCount(unpaidInvoices.size());

        // 5. Students per Level (Chart Data)
        List<EduLevel> levels = eduLevelRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        List<Enrollment> activeEnrollments = enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(yearId, "ACTIVE", 0);
        Map<Long, Long> studentsByLevelMap = new HashMap<>();

        for (Enrollment enroll : activeEnrollments) {
            SchoolClass sc = enroll.getSchoolClass();
            if (sc != null && sc.getGrade() != null && sc.getGrade().getEduLevel() != null) {
                Long lvlId = sc.getGrade().getEduLevel().getId();
                studentsByLevelMap.put(lvlId, studentsByLevelMap.getOrDefault(lvlId, 0L) + 1);
            }
        }

        List<LevelStudentDistributionDto> levelDistributions = new ArrayList<>();
        for (EduLevel lvl : levels) {
            long count = studentsByLevelMap.getOrDefault(lvl.getId(), 0L);
            String code = lvl.getNameEn() != null ? lvl.getNameEn() : ("LVL-" + lvl.getId());
            levelDistributions.add(new LevelStudentDistributionDto(lvl.getId(), lvl.getNameKm(), code, count));
        }
        dto.setStudentsPerLevel(levelDistributions);

        // 6. Honor Roll Highlights
        List<ResultSummary> topSummaries = resultSummaryRepository.findTop5ByIsDeletedOrderByAverageScoreDesc(0);
        List<DashboardHonorRollDto> honorRoll = new ArrayList<>();
        int rank = 1;
        for (ResultSummary rs : topSummaries) {
            Enrollment enroll = rs.getEnrollment();
            if (enroll != null && enroll.getStudent() != null) {
                Student s = enroll.getStudent();
                DashboardHonorRollDto hDto = new DashboardHonorRollDto();
                hDto.setStudentId(s.getId());
                hDto.setStudentCode(s.getCode());
                hDto.setStudentNameKm(s.getNameKm());
                hDto.setStudentNameEn(s.getNameEn());
                hDto.setClassName(rs.getSchoolClass() != null ? rs.getSchoolClass().getName() : null);
                hDto.setAverageScore(rs.getAverageScore());
                hDto.setRankPosition(rs.getRankPosition() != null ? rs.getRankPosition() : rank++);
                honorRoll.add(hDto);
            }
        }
        dto.setHonorRollHighlights(honorRoll);

        // 7. Upcoming Events
        List<SchoolEvent> upcomingEvents = schoolEventRepository.findEventsBetweenDates(today, today.plusMonths(2));
        List<DashboardEventDto> eventDtos = upcomingEvents.stream().limit(5).map(ev -> {
            DashboardEventDto ed = new DashboardEventDto();
            ed.setId(ev.getId());
            ed.setTitle(ev.getTitle());
            ed.setType(ev.getType());
            ed.setStartDate(ev.getStartDate());
            ed.setEndDate(ev.getEndDate());
            ed.setColor(ev.getColor());
            ed.setDescription(ev.getDescription());
            return ed;
        }).collect(Collectors.toList());
        dto.setUpcomingEvents(eventDtos);

        // Cache for 30 seconds
        executiveCache.put(cacheKey, new CacheEntry<>(dto, 30_000L));
        return dto;
    }

    /**
     * Teacher Dashboard: ទិន្នន័យសម្រាប់គ្រូបង្រៀន (TEACHER)
     */
    @Transactional(readOnly = true)
    public TeacherDashboardDto getTeacherDashboard(String username, Long branchId, Long academicYearId) {
        Long yearId = resolveAcademicYearId(academicYearId);
        TeacherDashboardDto dto = new TeacherDashboardDto();

        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(username, 0).orElse(null);
        Staff staff = user != null ? staffRepository.findBySysUserIdAndIsDeleted(user.getId(), 0).orElse(null) : null;

        Long teacherId = staff != null ? staff.getId() : null;
        dto.setTeacherStaffId(teacherId);
        dto.setTeacherName(staff != null ? staff.getNameKm() : (user != null ? user.getFullNameKh() : username));

        if (teacherId == null) {
            // Empty state for teacher without staff record
            return dto;
        }

        // 1. Teacher Classes (Homeroom + Subject Teacher)
        List<SchoolClass> homeroomClasses = schoolClassRepository.findAllByHomeroomTeacherIdAndIsDeleted(teacherId, 0);
        List<ClassSubjectTeacher> subjectAssignments = classSubjectTeacherRepository.findAllByTeacherIdAndIsDeleted(teacherId, 0);

        Map<Long, TeacherClassSummaryDto> myClassesMap = new LinkedHashMap<>();

        for (SchoolClass hc : homeroomClasses) {
            long studentCount = enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(hc.getId(), "ACTIVE", 0);
            TeacherClassSummaryDto cDto = new TeacherClassSummaryDto();
            cDto.setClassId(hc.getId());
            cDto.setClassName(hc.getName());
            cDto.setGradeName(hc.getGrade() != null ? hc.getGrade().getNameKm() : null);
            cDto.setStudentCount((int) studentCount);
            cDto.setShift(hc.getShift());
            cDto.setRoomName(hc.getRoom() != null ? hc.getRoom().getName() : null);
            cDto.setHomeroom(true);
            myClassesMap.put(hc.getId(), cDto);
        }

        for (ClassSubjectTeacher cst : subjectAssignments) {
            SchoolClass sc = cst.getSchoolClass();
            if (sc != null && !myClassesMap.containsKey(sc.getId())) {
                long studentCount = enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(sc.getId(), "ACTIVE", 0);
                TeacherClassSummaryDto cDto = new TeacherClassSummaryDto();
                cDto.setClassId(sc.getId());
                cDto.setClassName(sc.getName());
                cDto.setGradeName(sc.getGrade() != null ? sc.getGrade().getNameKm() : null);
                cDto.setStudentCount((int) studentCount);
                cDto.setShift(sc.getShift());
                cDto.setRoomName(sc.getRoom() != null ? sc.getRoom().getName() : null);
                cDto.setHomeroom(false);
                myClassesMap.put(sc.getId(), cDto);
            }
        }

        List<TeacherClassSummaryDto> myClassesList = new ArrayList<>(myClassesMap.values());
        dto.setMyClasses(myClassesList);
        dto.setMyClassesCount(myClassesList.size());
        dto.setMyStudentsCount(myClassesList.stream().mapToInt(TeacherClassSummaryDto::getStudentCount).sum());

        // 2. Attendance % for Teacher's Classes Today
        LocalDate today = LocalDate.now();
        List<Attendance> todayAttendances = attendanceRepository.findAllByAttendanceDateAndIsDeleted(today, 0);
        Set<Long> teacherClassIds = myClassesMap.keySet();

        long myPresent = 0;
        long myLate = 0;
        long myTotal = 0;

        for (Attendance a : todayAttendances) {
            if (a.getEnrollment() != null && a.getEnrollment().getSchoolClass() != null
                    && teacherClassIds.contains(a.getEnrollment().getSchoolClass().getId())) {
                myTotal++;
                if ("PRESENT".equalsIgnoreCase(a.getStatus())) myPresent++;
                else if ("LATE".equalsIgnoreCase(a.getStatus())) myLate++;
            }
        }

        if (myTotal > 0) {
            double pct = ((double) (myPresent + myLate) / myTotal) * 100.0;
            dto.setMyClassesTodayAttendancePercentage(Math.round(pct * 10.0) / 10.0);
        } else {
            dto.setMyClassesTodayAttendancePercentage(0.0);
        }

        // 3. Today's Timetable Schedule for Teacher
        DayOfWeek dow = today.getDayOfWeek();
        String dayOfWeekStr = dow.name(); // MONDAY, TUESDAY, etc.
        List<TimetableEntry> todaySlots = timetableEntryRepository.findAllByTeacherIdAndDayOfWeekAndIsDeleted(teacherId, dayOfWeekStr, 0);

        List<TeacherTimetableSlotDto> timetableDtos = todaySlots.stream().map(slot -> {
            Integer period = slot.getTimeSlot() != null ? slot.getTimeSlot().getSortOrder() : null;
            String startTime = slot.getTimeSlot() != null && slot.getTimeSlot().getStartTime() != null ? slot.getTimeSlot().getStartTime().toString() : null;
            String endTime = slot.getTimeSlot() != null && slot.getTimeSlot().getEndTime() != null ? slot.getTimeSlot().getEndTime().toString() : null;
            String subj = slot.getSubject() != null ? slot.getSubject().getNameKm() : null;
            String cName = slot.getSchoolClass() != null ? slot.getSchoolClass().getName() : null;
            String rName = slot.getRoom() != null ? slot.getRoom().getName() : null;

            return new TeacherTimetableSlotDto(period, startTime, endTime, subj, cName, rName);
        }).sorted(Comparator.comparing(t -> t.getPeriodNumber() != null ? t.getPeriodNumber() : 0))
          .collect(Collectors.toList());

        dto.setTodayTimetable(timetableDtos);

        // 4. Upcoming Events
        List<SchoolEvent> upcoming = schoolEventRepository.findEventsBetweenDates(today, today.plusMonths(1));
        dto.setUpcomingEvents(upcoming.stream().limit(5).map(ev -> {
            DashboardEventDto ed = new DashboardEventDto();
            ed.setId(ev.getId());
            ed.setTitle(ev.getTitle());
            ed.setType(ev.getType());
            ed.setStartDate(ev.getStartDate());
            ed.setEndDate(ev.getEndDate());
            ed.setColor(ev.getColor());
            return ed;
        }).collect(Collectors.toList()));

        return dto;
    }

    /**
     * Cashier Dashboard: ទិន្នន័យសម្រាប់បេឡាធិការ (CASHIER, ACCOUNTANT)
     */
    @Transactional(readOnly = true)
    public CashierDashboardDto getCashierDashboard(String username, Long branchId) {
        Long branch = branchId != null ? branchId : 1L;
        CashierDashboardDto dto = new CashierDashboardDto();

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);

        // 1. Payments collected today by user or branch
        List<Payment> todayPayments = paymentRepository.findPaymentsBetween(todayStart, todayEnd);
        BigDecimal totalColl = BigDecimal.ZERO;
        BigDecimal cashSum = BigDecimal.ZERO;
        BigDecimal bankSum = BigDecimal.ZERO;
        BigDecimal qrSum = BigDecimal.ZERO;

        for (Payment p : todayPayments) {
            BigDecimal amt = p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO;
            totalColl = totalColl.add(amt);

            String method = p.getPaymentMethod() != null ? p.getPaymentMethod().toUpperCase() : "CASH";
            if (method.contains("CASH")) cashSum = cashSum.add(amt);
            else if (method.contains("BANK")) bankSum = bankSum.add(amt);
            else if (method.contains("QR")) qrSum = qrSum.add(amt);
            else cashSum = cashSum.add(amt);
        }

        // Also add today POS Sales
        List<PosSale> todaySales = posSaleRepository.findByBranchIdAndDateRange(branch, todayStart, todayEnd);
        for (PosSale s : todaySales) {
            if ("COMPLETED".equalsIgnoreCase(s.getSaleStatus())) {
                BigDecimal paid = s.getPaid() != null ? s.getPaid() : BigDecimal.ZERO;
                totalColl = totalColl.add(paid);

                String method = s.getPaymentMethod() != null ? s.getPaymentMethod().toUpperCase() : "CASH";
                if (method.contains("CASH")) cashSum = cashSum.add(paid);
                else if (method.contains("BANK")) bankSum = bankSum.add(paid);
                else if (method.contains("QR")) qrSum = qrSum.add(paid);
                else cashSum = cashSum.add(paid);
            }
        }

        dto.setTodayCollectionTotal(totalColl);
        dto.setTodayCashAmount(cashSum);
        dto.setTodayBankAmount(bankSum);
        dto.setTodayQrAmount(qrSum);
        dto.setTodayTransactionCount(todayPayments.size() + todaySales.size());

        // 2. Unpaid Invoices
        List<Invoice> unpaidInvoices = invoiceRepository.findByStatusInAndIsDeleted(List.of("UNPAID", "PARTIAL"), 0);
        BigDecimal unpaidTotal = BigDecimal.ZERO;
        for (Invoice inv : unpaidInvoices) {
            BigDecimal balance = inv.getBalanceAmount() != null ? inv.getBalanceAmount() :
                    (inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO);
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                unpaidTotal = unpaidTotal.add(balance);
            }
        }
        dto.setUnpaidInvoicesCount(unpaidInvoices.size());
        dto.setUnpaidInvoicesTotal(unpaidTotal);

        // 3. Recent 5 Payments
        List<Payment> recentPayments = paymentRepository.findAllActive().stream().limit(5).collect(Collectors.toList());
        List<CashierRecentPaymentDto> recentDtos = recentPayments.stream().map(p -> {
            CashierRecentPaymentDto rd = new CashierRecentPaymentDto();
            rd.setId(p.getId());
            rd.setReceiptNo(p.getReceiptNo());
            rd.setInvoiceNo(p.getInvoice() != null ? p.getInvoice().getInvoiceNo() : null);
            if (p.getInvoice() != null && p.getInvoice().getEnrollment() != null && p.getInvoice().getEnrollment().getStudent() != null) {
                rd.setStudentName(p.getInvoice().getEnrollment().getStudent().getNameKm());
            }
            rd.setAmount(p.getAmount());
            rd.setCurrency(p.getCurrency());
            rd.setMethod(p.getPaymentMethod());
            rd.setPaidAt(p.getPaidAt());
            return rd;
        }).collect(Collectors.toList());

        dto.setRecentPayments(recentDtos);
        return dto;
    }

    private Long resolveAcademicYearId(Long passedId) {
        if (passedId != null) return passedId;
        return academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)
                .map(AcademicYear::getId)
                .orElse(1L);
    }
}
