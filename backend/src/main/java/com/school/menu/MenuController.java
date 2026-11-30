package com.school.menu;

import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.calendar.SchoolEventRepository;
import com.school.common.dto.ApiResponse;
import com.school.promotion.PromotionBatchRepository;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.branch.BranchRepository;
import com.school.institution.level.EduLevelRepository;
import com.school.staff.StaffRepository;
import com.school.user.SysUserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller សម្រាប់ផ្តល់ចំនួនទិន្នន័យលើស្លាក Badge នៃ Sidebar Menu
 */
@RestController
@RequestMapping("/api/menu")
@Tag(name = "ម៉ឺនុយប្រព័ន្ធ (System Menu)", description = "APIs សម្រាប់ទាញយកចំនួនទិន្នន័យ (Count Badges) នៃម៉ូឌុលនីមួយៗ")
public class MenuController {

    private final SysUserRepository sysUserRepository;
    private final BranchRepository branchRepository;
    private final EduLevelRepository eduLevelRepository;
    private final AcademicYearRepository academicYearRepository;
    private final StaffRepository staffRepository;
    private final SubjectRepository subjectRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final RoomRepository roomRepository;
    private final com.school.timetable.TimetableEntryRepository timetableEntryRepository;
    private final com.school.student.StudentRepository studentRepository;
    private final com.school.student.EnrollmentRepository enrollmentRepository;
    private final com.school.attendance.AttendanceService attendanceService;
    private final com.school.score.ExamRepository examRepository;
    private final com.school.tracking.CertificateIssueRepository certificateIssueRepository;
    private final com.school.tracking.StudyTrackingRepository studyTrackingRepository;
    private final com.school.finance.FeeItemRepository feeItemRepository;
    private final com.school.finance.PaymentRepository paymentRepository;
    private final com.school.finance.InvoiceRepository invoiceRepository;
    private final com.school.transport.BusRouteRepository busRouteRepository;
    private final com.school.transport.BusAssignmentRepository busAssignmentRepository;
    private final com.school.daycare.DaycareEnrollmentRepository daycareEnrollmentRepository;
    private final com.school.inventory.ItemRepository itemRepository;
    private final com.school.pos.PosSaleRepository posSaleRepository;
    private final com.school.finance.ExpenseRepository expenseRepository;
    private final com.school.letter.LetterIssueRepository letterIssueRepository;
    private final com.school.library.BookRepository bookRepository;
    private final com.school.library.BorrowRepository borrowRepository;
    private final com.school.lab.ComputerRepository computerRepository;
    private final com.school.lab.LabBookingRepository labBookingRepository;
    private final com.school.lab.LabIssueRepository labIssueRepository;
    private final SchoolEventRepository schoolEventRepository;
    private final PromotionBatchRepository promotionBatchRepository;
    private final com.school.common.audit.AuditLogRepository auditLogRepository;
    private final com.school.staff.attendance.StaffAttendanceRepository staffAttendanceRepository;

    public MenuController(
            SysUserRepository sysUserRepository,
            BranchRepository branchRepository,
            EduLevelRepository eduLevelRepository,
            AcademicYearRepository academicYearRepository,
            StaffRepository staffRepository,
            SubjectRepository subjectRepository,
            SchoolClassRepository schoolClassRepository,
            RoomRepository roomRepository,
            com.school.timetable.TimetableEntryRepository timetableEntryRepository,
            com.school.student.StudentRepository studentRepository,
            com.school.student.EnrollmentRepository enrollmentRepository,
            com.school.attendance.AttendanceService attendanceService,
            com.school.score.ExamRepository examRepository,
            com.school.tracking.CertificateIssueRepository certificateIssueRepository,
            com.school.tracking.StudyTrackingRepository studyTrackingRepository,
            com.school.finance.FeeItemRepository feeItemRepository,
            com.school.finance.PaymentRepository paymentRepository,
            com.school.finance.InvoiceRepository invoiceRepository,
            com.school.transport.BusRouteRepository busRouteRepository,
            com.school.transport.BusAssignmentRepository busAssignmentRepository,
            com.school.daycare.DaycareEnrollmentRepository daycareEnrollmentRepository,
            com.school.inventory.ItemRepository itemRepository,
            com.school.pos.PosSaleRepository posSaleRepository,
            com.school.finance.ExpenseRepository expenseRepository,
            com.school.letter.LetterIssueRepository letterIssueRepository,
            com.school.library.BookRepository bookRepository,
            com.school.library.BorrowRepository borrowRepository,
            com.school.lab.ComputerRepository computerRepository,
            com.school.lab.LabBookingRepository labBookingRepository,
            com.school.lab.LabIssueRepository labIssueRepository,
            SchoolEventRepository schoolEventRepository,
            PromotionBatchRepository promotionBatchRepository,
            com.school.common.audit.AuditLogRepository auditLogRepository,
            com.school.staff.attendance.StaffAttendanceRepository staffAttendanceRepository
    ) {
        this.sysUserRepository = sysUserRepository;
        this.branchRepository = branchRepository;
        this.eduLevelRepository = eduLevelRepository;
        this.academicYearRepository = academicYearRepository;
        this.staffRepository = staffRepository;
        this.subjectRepository = subjectRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.roomRepository = roomRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceService = attendanceService;
        this.examRepository = examRepository;
        this.certificateIssueRepository = certificateIssueRepository;
        this.studyTrackingRepository = studyTrackingRepository;
        this.feeItemRepository = feeItemRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.busRouteRepository = busRouteRepository;
        this.busAssignmentRepository = busAssignmentRepository;
        this.daycareEnrollmentRepository = daycareEnrollmentRepository;
        this.itemRepository = itemRepository;
        this.posSaleRepository = posSaleRepository;
        this.expenseRepository = expenseRepository;
        this.letterIssueRepository = letterIssueRepository;
        this.bookRepository = bookRepository;
        this.borrowRepository = borrowRepository;
        this.computerRepository = computerRepository;
        this.labBookingRepository = labBookingRepository;
        this.labIssueRepository = labIssueRepository;
        this.schoolEventRepository = schoolEventRepository;
        this.promotionBatchRepository = promotionBatchRepository;
        this.auditLogRepository = auditLogRepository;
        this.staffAttendanceRepository = staffAttendanceRepository;
    }

    @GetMapping("/counts")
    @Operation(summary = "ទាញយកចំនួន Badge សម្រាប់ម៉ឺនុយ", description = "ផ្តល់ចំនួនសរុបនៃទិន្នន័យតាមម៉ូឌុលនីមួយៗ (ម៉ូឌុលដែលមិនទាន់សាងសង់នឹងត្រឡប់ 0)")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getMenuCounts() {
        Map<String, Long> counts = new HashMap<>();

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 1): អ្នកប្រើប្រាស់
        long activeUserCount = sysUserRepository.countByIsDeletedAndIsActive(0, 1);
        counts.put("users", activeUserCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 2): សាខា, កម្រិតសិក្សា, ឆ្នាំសិក្សា
        long activeBranchCount = branchRepository.countByIsDeletedAndIsActive(0, 1);
        counts.put("branches", activeBranchCount);

        long levelCount = eduLevelRepository.countByIsDeleted(0);
        counts.put("levels", levelCount);

        long academicYearCount = academicYearRepository.countByIsDeleted(0);
        counts.put("academic-years", academicYearCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 3): បុគ្គលិក និងគ្រូបង្រៀន
        long staffCount = staffRepository.countByIsDeletedAndStatus(0, "ACTIVE");
        counts.put("staff", staffCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 4): មុខវិជ្ជា, ថ្នាក់រៀន, បន្ទប់រៀន
        long subjectCount = subjectRepository.countByIsDeleted(0);
        counts.put("subjects", subjectCount);

        long classCount = schoolClassRepository.countByIsDeleted(0);
        counts.put("classes", classCount);

        long roomCount = roomRepository.countByIsDeleted(0);
        counts.put("rooms", roomCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 5): កាលវិភាគបង្រៀន
        long timetableCount = timetableEntryRepository.countByIsDeleted(0);
        counts.put("timetable", timetableCount);
        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 6): បញ្ជីសិស្សានុសិស្ស និងការចុះឈ្មោះ
        long studentCount = studentRepository.countByIsDeleted(0);
        counts.put("students", studentCount);

        long activeEnrollmentCount = enrollmentRepository.countByStatusAndIsDeleted("ACTIVE", 0);
        counts.put("enrollments", activeEnrollmentCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 7): វត្តមានសិស្ស (Today's Attendance % as real number)
        long todayAttendancePct = attendanceService.getTodayAttendancePercentage();
        counts.put("attendance", todayAttendancePct);
        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 8): ពិន្ទុ & ចំណាត់ថ្នាក់ (ចំនួនការប្រឡង)
        long examCount = examRepository.countByIsDeleted(0);
        counts.put("scores", examCount);
        counts.put("scores_ranking", examCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 9): សៀវភៅតាមដាន & ប័ណ្ណសរសើរ
        long trackingCount = studyTrackingRepository.countByIsDeleted(0);
        counts.put("tracking", trackingCount);
        counts.put("study_records", trackingCount);
        long certificateCount = certificateIssueRepository.countByIsDeleted(0);
        counts.put("certificates", certificateCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 10): ថ្លៃសិក្សា, វិក្កយបត្រ, ការទូទាត់ប្រាក់
        long feeCount = feeItemRepository.countByIsDeleted(0);
        counts.put("fees", feeCount);
        long paymentCount = paymentRepository.countByIsDeleted(0);
        counts.put("payments", paymentCount);
        long invoiceCount = invoiceRepository.countByIsDeleted(0);
        counts.put("invoices", invoiceCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 11): សេវាដឹកជញ្ជូនរថយន្តក្រុង & Day Care
        long busCount = busRouteRepository.countByIsDeleted(0);
        long daycareCount = daycareEnrollmentRepository.countByIsDeleted(0);
        counts.put("bus", busCount);
        counts.put("bus_daycare", busCount);
        counts.put("bus_assignments", busAssignmentRepository.countByIsDeleted(0));
        counts.put("daycare", daycareCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 12): ឃ្លាំង, POS, ចំណាយ, និងរបាយការណ៍
        long itemCount = itemRepository.countByBranchIdAndIsDeleted(1L, 0);
        long lowStockCount = itemRepository.countLowStockItems(1L);
        long todaySalesCount = posSaleRepository.countTodaySales(1L, java.time.LocalDate.now().atStartOfDay());
        long monthExpensesCount = expenseRepository.countMonthExpenses(1L, java.time.LocalDate.now().withDayOfMonth(1), java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1));

        counts.put("inventory", itemCount);
        counts.put("low_stock", lowStockCount);
        counts.put("pos_sales", todaySalesCount);
        counts.put("expenses", monthExpensesCount);
        counts.put("reports", todaySalesCount + monthExpensesCount);
        counts.put("income_expense_reports", todaySalesCount + monthExpensesCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 13): ចេញលិខិតរដ្ឋបាល, បណ្ណាល័យ, បន្ទប់កុំព្យូទ័រ
        long letterCount = letterIssueRepository.countByBranchIdAndIsDeleted(1L, 0);
        long bookCount = bookRepository.countByBranchIdAndIsDeleted(1L, 0);
        long activeBorrows = borrowRepository.countByBranchIdAndStatusAndIsDeleted(1L, "BORROWED", 0);
        long overdueBorrows = borrowRepository.countOverdueBorrows(1L, java.time.LocalDateTime.now());
        long computerCount = computerRepository.countByBranchIdAndIsDeleted(1L, 0);
        long labBookingCount = labBookingRepository.countByBranchIdAndStatusAndIsDeleted(1L, "CONFIRMED", 0);
        long labIssueCount = labIssueRepository.countByBranchIdAndStatusNotAndIsDeleted(1L, "RESOLVED", 0);

        counts.put("letters", letterCount);
        counts.put("admin_letters", letterCount);
        counts.put("books", bookCount);
        counts.put("library_books", bookCount);
        counts.put("borrows", activeBorrows);
        counts.put("overdue_borrows", overdueBorrows);
        counts.put("computers", computerCount);
        counts.put("computer_lab", computerCount);
        counts.put("lab_bookings", labBookingCount);
        counts.put("lab_issues", labIssueCount);

        // ម៉ូឌុលដែលបានសាងសង់រួចរាល់ (Step 14): ផែនការណ៍ & ប្រតិទិនសាលា, ឡើងថ្នាក់សិស្ស
        long eventCount = schoolEventRepository.countByBranchIdAndIsDeleted(1L, 0);
        long holidayCount = schoolEventRepository.countByBranchIdAndTypeAndIsDeleted(1L, "HOLIDAY", 0);
        long draftPromotionCount = promotionBatchRepository.countByBranchIdAndStatusAndIsDeleted(1L, "DRAFT", 0);

        counts.put("events", eventCount);
        counts.put("holidays", holidayCount);
        counts.put("academic_calendar", eventCount);
        counts.put("promotions", draftPromotionCount);

        // ADD-ON B: កំណត់ត្រាសវនកម្ម (Audit Logs) ថ្ងៃនេះ
        java.time.LocalDateTime startOfToday = java.time.LocalDate.now().atStartOfDay();
        java.time.LocalDateTime endOfToday = java.time.LocalDate.now().atTime(java.time.LocalTime.MAX);
        long todayAuditLogs = auditLogRepository.countTodayAuditLogs(startOfToday, endOfToday);
        counts.put("audit_logs", todayAuditLogs);

        // ADD-ON A: វត្តមានបុគ្គលិក (Staff Attendance) វត្តមានថ្ងៃនេះ
        long todayStaffPresent = staffAttendanceRepository.countTodayPresentStaff(java.time.LocalDate.now());
        counts.put("staff_attendance", todayStaffPresent);

        return ResponseEntity.ok(ApiResponse.ok("ទាញយកចំនួន Badge ជោគជ័យ", counts));
    }
}
