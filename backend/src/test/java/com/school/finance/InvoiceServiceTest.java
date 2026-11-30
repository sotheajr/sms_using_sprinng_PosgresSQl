package com.school.finance;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.finance.dto.BulkGenerateInvoicesRequest;
import com.school.finance.dto.BulkGenerateInvoicesResultDto;
import com.school.finance.dto.CancelInvoiceRequest;
import com.school.finance.dto.InvoiceDto;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceLineRepository invoiceLineRepository;
    @Mock
    private FeeItemRepository feeItemRepository;
    @Mock
    private DiscountRuleRepository discountRuleRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private AcademicYearRepository academicYearRepository;
    @Mock
    private SchoolClassRepository schoolClassRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private com.school.transport.BusAssignmentRepository busAssignmentRepository;
    @Mock
    private com.school.daycare.DaycareEnrollmentRepository daycareEnrollmentRepository;

    private InvoiceService invoiceService;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(
                invoiceRepository,
                invoiceLineRepository,
                feeItemRepository,
                discountRuleRepository,
                enrollmentRepository,
                academicYearRepository,
                schoolClassRepository,
                auditLogService,
                busAssignmentRepository,
                daycareEnrollmentRepository
        );
    }

    @Test
    @DisplayName("បង្កើតវិក្កយបត្រទាំងថ្នាក់ ហើយបង្កើតម្តងទៀតមិនស្ទួន (Checklist 1)")
    void testBulkGenerateInvoices_SkipDuplicates() {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);
        schoolClass.setName("ថ្នាក់ទី ៧A");

        AcademicYear academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");

        Student s1 = new Student();
        s1.setId(101L);
        s1.setNameKm("សេង ពិសី");
        Enrollment e1 = new Enrollment();
        e1.setId(1L);
        e1.setStudent(s1);
        e1.setSchoolClass(schoolClass);

        Student s2 = new Student();
        s2.setId(102L);
        s2.setNameKm("កែវ វិចិត្រ");
        Enrollment e2 = new Enrollment();
        e2.setId(2L);
        e2.setStudent(s2);
        e2.setSchoolClass(schoolClass);

        FeeItem fee = new FeeItem();
        fee.setId(1L);
        fee.setCode("FEE-TUI-G7");
        fee.setNameKm("ថ្លៃសិក្សា");
        fee.setFeeType("TUITION");
        fee.setAmount(new BigDecimal("60.00"));
        fee.setCurrency("USD");

        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(academicYear));
        when(enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0))
                .thenReturn(List.of(e1, e2));
        when(feeItemRepository.findApplicableFeesForGrade(any())).thenReturn(List.of(fee));

        // e1 already has invoice for 2026-11
        Invoice existingInv = new Invoice();
        existingInv.setId(50L);
        existingInv.setInvoiceNo("INV-202611-0001");
        when(invoiceRepository.findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(1L, "2026-11", 0, "CANCELLED"))
                .thenReturn(Optional.of(existingInv));

        // e2 has no existing invoice
        when(invoiceRepository.findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(2L, "2026-11", 0, "CANCELLED"))
                .thenReturn(Optional.empty());

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> {
            Invoice i = inv.getArgument(0);
            i.setId(51L);
            return i;
        });

        BulkGenerateInvoicesRequest req = new BulkGenerateInvoicesRequest();
        req.setClassId(10L);
        req.setAcademicYearId(1L);
        req.setBillingMonth("2026-11");

        SysUser user = new SysUser();
        user.setUsername("developer");

        BulkGenerateInvoicesResultDto result = invoiceService.bulkGenerateInvoices(req, user);

        assertNotNull(result);
        assertEquals(1, result.getGeneratedCount(), "បង្កើតបាន 1 សម្រាប់សិស្សដែលមិនទាន់មានវិក្កយបត្រ");
        assertEquals(1, result.getSkippedCount(), "រំលង 1 ដោយសារមានវិក្កយបត្ររួចហើយមិនស្ទួន");
        assertEquals(1, result.getSkippedStudentNames().size());
        assertTrue(result.getSkippedStudentNames().get(0).contains("សេង ពិសី"));
    }

    @Test
    @DisplayName("លុបចោលវិក្កយបត្រដែលមានការបង់ប្រាក់រួចហើយ ត្រូវបដិសេធ")
    void testCancelInvoice_HasPayments_ThrowsException() {
        Invoice invoice = new Invoice();
        invoice.setId(1L);
        invoice.setInvoiceNo("INV-202611-0001");
        invoice.setStatus("PARTIAL");
        invoice.setPaidAmount(new BigDecimal("30.00"));
        invoice.setBalanceAmount(new BigDecimal("30.00"));

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));

        CancelInvoiceRequest req = new CancelInvoiceRequest("ច្រឡំ");
        SysUser user = new SysUser();
        user.setUsername("developer");

        BadRequestException ex = assertThrows(BadRequestException.class, () -> invoiceService.cancelInvoice(1L, req, user));
        assertTrue(ex.getMessage().contains("ដែលមានការបង់ប្រាក់រួចហើយ"));
    }

    @Test
    @DisplayName("លុបចោលវិក្កយបត្រជោគជ័យ និងកត់ត្រាសវនកម្ម (Audit Log)")
    void testCancelInvoice_Success_WritesAuditLog() {
        Invoice invoice = new Invoice();
        invoice.setId(2L);
        invoice.setInvoiceNo("INV-202611-0002");
        invoice.setStatus("UNPAID");
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setBalanceAmount(new BigDecimal("60.00"));
        invoice.setBranchId(1L);

        when(invoiceRepository.findById(2L)).thenReturn(Optional.of(invoice));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        CancelInvoiceRequest req = new CancelInvoiceRequest("សិស្សផ្លាស់ប្តូរថ្នាក់");
        SysUser user = new SysUser();
        user.setUsername("developer");

        InvoiceDto cancelled = invoiceService.cancelInvoice(2L, req, user);

        assertNotNull(cancelled);
        assertEquals("CANCELLED", cancelled.getStatus());
        assertEquals("សិស្សផ្លាស់ប្តូរថ្នាក់", cancelled.getCancellationReason());

        verify(auditLogService, times(1)).record(
                eq("CANCEL_INVOICE"),
                eq("INVOICE"),
                eq("2"),
                contains("សិស្សផ្លាស់ប្តូរថ្នាក់"),
                eq("UNPAID"),
                eq("CANCELLED"),
                eq("developer"),
                any(),
                eq(1L)
        );
    }

    @Test
    @DisplayName("បង្កើតវិក្កយបត្រខែថ្មី មានបន្ទាត់ថ្លៃឡាន និង Day Care ដោយស្វ័យប្រវត្តិ (Step 11 Integration)")
    void testBulkGenerateInvoices_WithActiveBusAndDaycare() {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);
        schoolClass.setName("ថ្នាក់ទី ៧A");

        AcademicYear academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("២០២៦-២០២៧");

        Student student = new Student();
        student.setId(100L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);
        enrollment.setSchoolClass(schoolClass);
        enrollment.setStatus("ACTIVE");
        enrollment.setBranchId(1L);

        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(academicYear));
        when(enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0))
                .thenReturn(List.of(enrollment));

        FeeItem tuitionFee = new FeeItem();
        tuitionFee.setId(1L);
        tuitionFee.setNameKm("ថ្លៃសិក្សាប្រចាំខែ");
        tuitionFee.setFeeType("TUITION");
        tuitionFee.setAmount(new BigDecimal("60.00"));
        tuitionFee.setCurrency("USD");
        when(feeItemRepository.findApplicableFeesForGrade(any())).thenReturn(List.of(tuitionFee));

        // Active Bus Assignment ($35.00)
        com.school.transport.BusRoute route = new com.school.transport.BusRoute();
        route.setName("ខ្សែរត់ទី ១");
        route.setMonthlyFee(new BigDecimal("35.00"));

        com.school.transport.BusStop stop = new com.school.transport.BusStop();
        stop.setName("ចំណតច្បារអំពៅ");

        com.school.transport.BusAssignment busAssign = new com.school.transport.BusAssignment();
        busAssign.setId(5L);
        busAssign.setRoute(route);
        busAssign.setStop(stop);
        busAssign.setStatus("ACTIVE");

        when(busAssignmentRepository.findActiveForStudentInMonth(eq(100L), any(), any()))
                .thenReturn(Optional.of(busAssign));

        // Active Day Care ($50.00)
        com.school.daycare.DaycareEnrollment daycareEnroll = new com.school.daycare.DaycareEnrollment();
        daycareEnroll.setId(8L);
        daycareEnroll.setCareType("DAY");
        daycareEnroll.setMonthlyFee(new BigDecimal("50.00"));
        daycareEnroll.setStatus("ACTIVE");

        when(daycareEnrollmentRepository.findActiveForStudentInMonth(eq(100L), any(), any()))
                .thenReturn(Optional.of(daycareEnroll));

        when(invoiceRepository.findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(
                eq(1L), eq("2026-11"), eq(0), eq("CANCELLED")
        )).thenReturn(Optional.empty());

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> {
            Invoice saved = inv.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        BulkGenerateInvoicesRequest req = new BulkGenerateInvoicesRequest();
        req.setClassId(10L);
        req.setAcademicYearId(1L);
        req.setBillingMonth("2026-11");

        SysUser user = new SysUser();
        user.setUsername("developer");

        BulkGenerateInvoicesResultDto result = invoiceService.bulkGenerateInvoices(req, user);

        assertEquals(1, result.getGeneratedCount());
        assertEquals(0, result.getSkippedCount());

        // Verify that saved invoice includes tuition ($60) + bus ($35) + daycare ($50) = $145.00
        verify(invoiceRepository).save(argThat(savedInvoice -> {
            assertEquals(3, savedInvoice.getLines().size()); // tuition, bus, daycare
            assertEquals(new BigDecimal("145.00"), savedInvoice.getTotalAmount());
            assertEquals(new BigDecimal("145.00"), savedInvoice.getBalanceAmount());
            return true;
        }));
    }
}
