package com.school.finance;

import com.school.common.exception.BadRequestException;
import com.school.finance.dto.CreatePaymentRequest;
import com.school.finance.dto.ExchangeRateDto;
import com.school.finance.dto.ReceiptDto;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private FeeService feeService;
    @Mock
    private InvoiceService invoiceService;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(
                paymentRepository,
                invoiceRepository,
                feeService,
                invoiceService,
                studentRepository,
                enrollmentRepository,
                schoolInfoRepository
        );
    }

    @Test
    @DisplayName("បង់លើសសមតុល្យ ត្រូវបដិសេធជាមួយសារខ្មែរ (Checklist 2)")
    void testProcessPayment_ExceedBalance_ThrowsException() {
        Invoice invoice = new Invoice();
        invoice.setId(10L);
        invoice.setInvoiceNo("INV-202611-0001");
        invoice.setTotalAmount(new BigDecimal("60.00"));
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setBalanceAmount(new BigDecimal("60.00"));
        invoice.setStatus("UNPAID");

        when(invoiceRepository.findById(10L)).thenReturn(Optional.of(invoice));

        CreatePaymentRequest req = new CreatePaymentRequest(10L, new BigDecimal("70.00"), "CASH", "បង់លើស");
        SysUser user = new SysUser();
        user.setUsername("cashier");

        BadRequestException ex = assertThrows(BadRequestException.class, () -> paymentService.processPayment(req, user));
        assertTrue(ex.getMessage().contains("លើសពីសមតុល្យនៅខ្វះ"), "ត្រូវបោះសារខ្មែរបញ្ជាក់ពីការបង់លើស");
    }

    @Test
    @DisplayName("បង់ផ្នែក (Partial Payment) បានជោគជ័យ និងស្ថានភាពប្តូរជា PARTIAL (Checklist 2)")
    void testProcessPayment_PartialPayment_Success() {
        Student student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);

        Invoice invoice = new Invoice();
        invoice.setId(10L);
        invoice.setInvoiceNo("INV-202611-0001");
        invoice.setEnrollment(enrollment);
        invoice.setTotalAmount(new BigDecimal("60.00"));
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setBalanceAmount(new BigDecimal("60.00"));
        invoice.setStatus("UNPAID");
        invoice.setBranchId(1L);

        when(invoiceRepository.findById(10L)).thenReturn(Optional.of(invoice));
        when(feeService.getCurrentExchangeRate()).thenReturn(new ExchangeRateDto(1L, LocalDate.now(), new BigDecimal("4100.00")));
        when(paymentRepository.getNextReceiptSeq()).thenReturn(5L);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        SchoolInfo school = new SchoolInfo();
        school.setNameKm("សាលារៀន ជំនាន់ថ្មី");
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.of(school));

        CreatePaymentRequest req = new CreatePaymentRequest(10L, new BigDecimal("25.00"), "CASH", "បង់មួយចំណែក");
        SysUser user = new SysUser();
        user.setUsername("cashier");
        user.setFullNameKh("អ្នកគិតលុយ គំរូ");

        ReceiptDto receipt = paymentService.processPayment(req, user);

        assertNotNull(receipt);
        assertEquals("RCP-2026-01-0005", receipt.getReceiptNo());
        assertEquals(new BigDecimal("25.00"), receipt.getAmountPaid());
        assertEquals(new BigDecimal("35.00"), receipt.getRemainingBalance());
        assertEquals("PARTIAL", invoice.getStatus());
        assertEquals(new BigDecimal("25.00"), invoice.getPaidAmount());
        assertEquals(new BigDecimal("35.00"), invoice.getBalanceAmount());
    }

    @Test
    @DisplayName("បង់គ្រប់ចំនួន (Full Payment) បានជោគជ័យ និងស្ថានភាពប្តូរជា PAID")
    void testProcessPayment_FullPayment_Success() {
        Student student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);

        Invoice invoice = new Invoice();
        invoice.setId(10L);
        invoice.setInvoiceNo("INV-202611-0001");
        invoice.setEnrollment(enrollment);
        invoice.setTotalAmount(new BigDecimal("60.00"));
        invoice.setPaidAmount(new BigDecimal("25.00"));
        invoice.setBalanceAmount(new BigDecimal("35.00"));
        invoice.setStatus("PARTIAL");
        invoice.setBranchId(1L);

        when(invoiceRepository.findById(10L)).thenReturn(Optional.of(invoice));
        when(feeService.getCurrentExchangeRate()).thenReturn(new ExchangeRateDto(1L, LocalDate.now(), new BigDecimal("4100.00")));
        when(paymentRepository.getNextReceiptSeq()).thenReturn(6L);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        SchoolInfo school = new SchoolInfo();
        school.setNameKm("សាលារៀន ជំនាន់ថ្មី");
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.of(school));

        CreatePaymentRequest req = new CreatePaymentRequest(10L, new BigDecimal("35.00"), "QR", "បង់បង្គ្រប់តាម KHQR");
        SysUser user = new SysUser();
        user.setUsername("cashier");

        ReceiptDto receipt = paymentService.processPayment(req, user);

        assertNotNull(receipt);
        assertEquals("RCP-2026-01-0006", receipt.getReceiptNo());
        assertEquals(new BigDecimal("35.00"), receipt.getAmountPaid());
        assertEquals(0, BigDecimal.ZERO.compareTo(receipt.getRemainingBalance()));
        assertEquals("PAID", invoice.getStatus());
        assertEquals(new BigDecimal("60.00"), invoice.getPaidAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getBalanceAmount()));
    }

    @Test
    @DisplayName("លេខបង្កាន់ដៃរត់តាមលំដាប់ដោយប្រើ Sequence (Checklist 3)")
    void testGenerateReceiptNo_Sequential() {
        when(paymentRepository.getNextReceiptSeq()).thenReturn(1L).thenReturn(2L);

        String r1 = paymentService.generateReceiptNo(1L);
        String r2 = paymentService.generateReceiptNo(1L);

        assertNotNull(r1);
        assertNotNull(r2);
        assertTrue(r1.endsWith("-0001"));
        assertTrue(r2.endsWith("-0002"));
    }
}
