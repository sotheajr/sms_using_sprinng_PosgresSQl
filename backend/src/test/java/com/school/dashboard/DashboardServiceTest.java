package com.school.dashboard;

import com.school.attendance.Attendance;
import com.school.attendance.AttendanceRepository;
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
import com.school.institution.level.Grade;
import com.school.pos.PosSale;
import com.school.pos.PosSaleRepository;
import com.school.score.ResultSummaryRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.timetable.TimeSlot;
import com.school.timetable.TimetableEntry;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private StaffRepository staffRepository;
    @Mock private SchoolClassRepository schoolClassRepository;
    @Mock private AttendanceRepository attendanceRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private PosSaleRepository posSaleRepository;
    @Mock private ExpenseRepository expenseRepository;
    @Mock private InvoiceRepository invoiceRepository;
    @Mock private EduLevelRepository eduLevelRepository;
    @Mock private SchoolEventRepository schoolEventRepository;
    @Mock private ResultSummaryRepository resultSummaryRepository;
    @Mock private TimetableEntryRepository timetableEntryRepository;
    @Mock private ClassSubjectTeacherRepository classSubjectTeacherRepository;
    @Mock private SysUserRepository sysUserRepository;
    @Mock private AcademicYearRepository academicYearRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        AcademicYear currentYear = new AcademicYear();
        currentYear.setId(1L);
        lenient().when(academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)).thenReturn(Optional.of(currentYear));
    }

    @Test
    void testExecutiveDashboard_AggregatesTotalsAndFinancials() {
        // Totals
        when(enrollmentRepository.countByAcademicYearIdAndStatusAndIsDeleted(1L, "ACTIVE", 0)).thenReturn(120L);
        when(staffRepository.countByIsDeletedAndStatus(0, "ACTIVE")).thenReturn(15L);
        when(schoolClassRepository.countByAcademicYearIdAndIsDeleted(1L, 0)).thenReturn(6L);

        // Attendance
        Attendance a1 = new Attendance();
        a1.setStatus("PRESENT");
        Attendance a2 = new Attendance();
        a2.setStatus("LATE");
        Attendance a3 = new Attendance();
        a3.setStatus("ABSENT");
        when(attendanceRepository.findAllByAttendanceDateAndIsDeleted(any(LocalDate.class), eq(0)))
                .thenReturn(List.of(a1, a2, a3));

        // Income & Expense
        Payment p = new Payment();
        p.setAmount(new BigDecimal("50.00"));
        when(paymentRepository.findPaymentsBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(p));

        PosSale sale = new PosSale();
        sale.setPaid(new BigDecimal("25.00"));
        when(posSaleRepository.findCompletedSalesBetween(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(sale));

        Expense expense = new Expense();
        expense.setAmount(new BigDecimal("30.00"));
        when(expenseRepository.findExpensesBetween(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(expense));

        // Unpaid Invoices
        Invoice inv = new Invoice();
        inv.setTotalAmount(new BigDecimal("100.00"));
        inv.setDiscountAmount(new BigDecimal("20.00"));
        inv.setPaidAmount(new BigDecimal("30.00"));
        inv.setBalanceAmount(new BigDecimal("50.00"));
        when(invoiceRepository.findByStatusInAndIsDeleted(anyList(), eq(0))).thenReturn(List.of(inv));

        // Levels & Events
        EduLevel primary = new EduLevel();
        primary.setId(1L);
        primary.setNameKm("បឋមសិក្សា");
        primary.setNameEn("Primary");
        when(eduLevelRepository.findAllByIsDeletedOrderBySortOrderAsc(0)).thenReturn(List.of(primary));
        when(schoolEventRepository.findEventsBetweenDates(any(LocalDate.class), any(LocalDate.class))).thenReturn(Collections.emptyList());

        ExecutiveDashboardDto result = dashboardService.getExecutiveDashboard(1L, 1L);

        assertNotNull(result);
        assertEquals(120L, result.getTotalStudents());
        assertEquals(15L, result.getTotalStaff());
        assertEquals(6L, result.getTotalClasses());
        // (1 present + 1 late) / 3 * 100 = 66.7%
        assertEquals(66.7, result.getTodayAttendancePercentage());
        assertEquals(new BigDecimal("75.00"), result.getThisMonthIncome());
        assertEquals(new BigDecimal("30.00"), result.getThisMonthExpense());
        assertEquals(new BigDecimal("45.00"), result.getThisMonthNetProfit());
        assertEquals(new BigDecimal("50.00"), result.getUnpaidInvoiceAmount());
        assertEquals(1, result.getUnpaidInvoiceCount());
    }

    @Test
    void testTeacherDashboard_ReturnsOwnClassesAndTimetable() {
        SysUser user = new SysUser();
        user.setId(10L);
        user.setUsername("teacher1");
        user.setFullNameKh("គ្រូ សុខ");
        when(sysUserRepository.findByUsernameAndIsDeleted("teacher1", 0)).thenReturn(Optional.of(user));

        Staff staff = new Staff();
        staff.setId(20L);
        staff.setNameKm("គ្រូ សុខ");
        when(staffRepository.findBySysUserIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(staff));

        // Homeroom Class
        SchoolClass hc = new SchoolClass();
        hc.setId(101L);
        hc.setName("ថ្នាក់ទី ៧ក");
        Grade g = new Grade();
        g.setNameKm("ថ្នាក់ទី ៧");
        hc.setGrade(g);
        hc.setShift("MORNING");
        when(schoolClassRepository.findAllByHomeroomTeacherIdAndIsDeleted(20L, 0)).thenReturn(List.of(hc));
        when(enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(101L, "ACTIVE", 0)).thenReturn(30L);

        // Subject assignment
        when(classSubjectTeacherRepository.findAllByTeacherIdAndIsDeleted(20L, 0)).thenReturn(Collections.emptyList());

        // Attendance
        when(attendanceRepository.findAllByAttendanceDateAndIsDeleted(any(LocalDate.class), eq(0))).thenReturn(Collections.emptyList());

        // Timetable
        TimetableEntry entry = new TimetableEntry();
        entry.setId(1L);
        TimeSlot ts = new TimeSlot();
        ts.setSortOrder(1);
        ts.setStartTime("07:30");
        ts.setEndTime("08:15");
        entry.setTimeSlot(ts);
        entry.setSchoolClass(hc);
        when(timetableEntryRepository.findAllByTeacherIdAndDayOfWeekAndIsDeleted(eq(20L), anyString(), eq(0)))
                .thenReturn(List.of(entry));

        when(schoolEventRepository.findEventsBetweenDates(any(LocalDate.class), any(LocalDate.class))).thenReturn(Collections.emptyList());

        TeacherDashboardDto dto = dashboardService.getTeacherDashboard("teacher1", 1L, 1L);

        assertNotNull(dto);
        assertEquals(20L, dto.getTeacherStaffId());
        assertEquals("គ្រូ សុខ", dto.getTeacherName());
        assertEquals(1, dto.getMyClassesCount());
        assertEquals(30, dto.getMyStudentsCount());
        assertEquals(1, dto.getTodayTimetable().size());
        assertEquals(1, dto.getTodayTimetable().get(0).getPeriodNumber());
    }

    @Test
    void testCashierDashboard_ReturnsTodayCollectionsAndUnpaidInvoices() {
        Payment p1 = new Payment();
        p1.setAmount(new BigDecimal("100.00"));
        p1.setPaymentMethod("CASH");

        Payment p2 = new Payment();
        p2.setAmount(new BigDecimal("50.00"));
        p2.setPaymentMethod("BANK_TRANSFER");

        when(paymentRepository.findPaymentsBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(p1, p2));

        PosSale s1 = new PosSale();
        s1.setPaid(new BigDecimal("25.00"));
        s1.setPaymentMethod("QR_KHQR");
        s1.setSaleStatus("COMPLETED");

        when(posSaleRepository.findByBranchIdAndDateRange(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(s1));

        Invoice inv1 = new Invoice();
        inv1.setTotalAmount(new BigDecimal("80.00"));
        inv1.setPaidAmount(BigDecimal.ZERO);
        inv1.setBalanceAmount(new BigDecimal("80.00"));
        when(invoiceRepository.findByStatusInAndIsDeleted(anyList(), eq(0))).thenReturn(List.of(inv1));

        when(paymentRepository.findAllActive()).thenReturn(Collections.emptyList());

        CashierDashboardDto dto = dashboardService.getCashierDashboard("cashier1", 1L);

        assertNotNull(dto);
        assertEquals(new BigDecimal("175.00"), dto.getTodayCollectionTotal());
        assertEquals(new BigDecimal("100.00"), dto.getTodayCashAmount());
        assertEquals(new BigDecimal("50.00"), dto.getTodayBankAmount());
        assertEquals(new BigDecimal("25.00"), dto.getTodayQrAmount());
        assertEquals(3, dto.getTodayTransactionCount());
        assertEquals(1, dto.getUnpaidInvoicesCount());
        assertEquals(new BigDecimal("80.00"), dto.getUnpaidInvoicesTotal());
    }
}
