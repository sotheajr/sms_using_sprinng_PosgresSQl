package com.school.finance;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.finance.dto.*;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final FeeService feeService;
    private final InvoiceService invoiceService;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SchoolInfoRepository schoolInfoRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            FeeService feeService,
            InvoiceService invoiceService,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            SchoolInfoRepository schoolInfoRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.feeService = feeService;
        this.invoiceService = invoiceService;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.schoolInfoRepository = schoolInfoRepository;
    }

    // ==========================================
    // បង្កើតលេខបង្កាន់ដៃតាមសាខា (Sequential Receipt No per Branch)
    // ==========================================
    public synchronized String generateReceiptNo(Long branchId) {
        String yearStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        long bId = branchId != null ? branchId : 1L;
        long nextSeq = 1L;
        try {
            Long seq = paymentRepository.getNextReceiptSeq();
            if (seq != null) {
                nextSeq = seq;
            }
        } catch (Exception e) {
            nextSeq = paymentRepository.countByIsDeleted(0) + 1;
        }
        return String.format("RCP-%s-%02d-%04d", yearStr, bId, nextSeq);
    }

    // ==========================================
    // ១. ស្វែងរកសិស្សសម្រាប់ Cashier (Search Student for Cashier)
    // ==========================================
    @Transactional(readOnly = true)
    public CashierStudentDto getCashierStudent(String studentCodeOrId) {
        Student student = null;
        if (studentCodeOrId.matches("\\d+")) {
            Long id = Long.parseLong(studentCodeOrId);
            student = studentRepository.findByIdAndIsDeleted(id, 0).orElse(null);
        }
        if (student == null) {
            student = studentRepository.findByCodeIgnoreCaseAndIsDeleted(studentCodeOrId.trim(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សដែលមានអត្តលេខ ឬកូដ '" + studentCodeOrId + "' ឡើយ!"));
        }

        CashierStudentDto dto = new CashierStudentDto();
        dto.setStudentId(student.getId());
        dto.setStudentCode(student.getCode());
        dto.setStudentNameKm(student.getNameKm());
        dto.setStudentNameEn(student.getNameEn());
        dto.setGender(student.getGender());

        // Find active enrollment and class
        Enrollment activeEnrollment = enrollmentRepository
                .findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(student.getId(), "ACTIVE", 0)
                .orElse(null);

        if (activeEnrollment != null && activeEnrollment.getSchoolClass() != null) {
            dto.setClassName(activeEnrollment.getSchoolClass().getName());
        }

        // Outstanding invoices
        List<InvoiceDto> outInvoices = invoiceService.getOutstandingInvoicesByStudentId(student.getId());
        dto.setOutstandingInvoices(outInvoices);

        BigDecimal totalBal = outInvoices.stream()
                .map(InvoiceDto::getBalanceAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalOutstandingBalance(totalBal);

        return dto;
    }

    // ==========================================
    // ២. ដំណើរការទូទាត់ប្រាក់ (Process Payment)
    // Rule 1: A payment cannot exceed the balance
    // Rule 2: Partial payments are allowed
    // ==========================================
    public ReceiptDto processPayment(CreatePaymentRequest req, SysUser user) {
        Invoice invoice = invoiceRepository.findById(req.getInvoiceId())
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រ ID " + req.getInvoiceId()));

        if ("CANCELLED".equals(invoice.getStatus())) {
            throw new BadRequestException("មិនអាចបង់ប្រាក់លើវិក្កយបត្រដែលបានលុបចោលឡើយ!");
        }

        if ("PAID".equals(invoice.getStatus()) || invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(String.format("វិក្កយបត្រលេខ %s ត្រូវបានទូទាត់រួចរាល់ហើយ!", invoice.getInvoiceNo()));
        }

        // Rule: Payment cannot exceed balance!
        if (req.getAmount().compareTo(invoice.getBalanceAmount()) > 0) {
            throw new BadRequestException(String.format(
                    "ចំនួនទឹកប្រាក់បង់ ($%.2f) លើសពីសមតុល្យនៅខ្វះ ($%.2f) នៃវិក្កយបត្រ!",
                    req.getAmount(), invoice.getBalanceAmount()
            ));
        }

        // Get Exchange Rate
        ExchangeRateDto exchRate = feeService.getCurrentExchangeRate();
        BigDecimal rate = exchRate.getUsdToKhr();
        BigDecimal amountKhr = req.getAmount().multiply(rate).setScale(2, RoundingMode.HALF_UP);

        BigDecimal previousPaid = invoice.getPaidAmount();

        // Create Payment entity
        Payment payment = new Payment();
        payment.setReceiptNo(generateReceiptNo(invoice.getBranchId()));
        payment.setInvoice(invoice);
        payment.setAmount(req.getAmount());
        payment.setCurrency(req.getCurrency() != null ? req.getCurrency() : "USD");
        payment.setExchangeRate(rate);
        payment.setAmountKhr(amountKhr);
        payment.setPaymentMethod(req.getPaymentMethod().toUpperCase());
        payment.setPaidAt(LocalDateTime.now());
        payment.setReceivedBy(user);
        payment.setNote(req.getNote());
        payment.setBranchId(invoice.getBranchId());
        payment.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
        payment.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        payment = paymentRepository.save(payment);

        // Update Invoice amounts and status
        BigDecimal newPaid = previousPaid.add(req.getAmount());
        BigDecimal newBalance = invoice.getTotalAmount().subtract(newPaid);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            newBalance = BigDecimal.ZERO;
        }

        invoice.setPaidAmount(newPaid);
        invoice.setBalanceAmount(newBalance);

        if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus("PAID");
        } else {
            invoice.setStatus("PARTIAL");
        }

        invoiceRepository.save(invoice);

        // Build Receipt DTO
        return buildReceiptDto(payment, invoice, previousPaid, newBalance);
    }

    // ==========================================
    // ៣. បោះពុម្ពបង្កាន់ដៃទទួលប្រាក់ជាអក្សរខ្មែរ (Print Khmer Receipt)
    // ==========================================
    @Transactional(readOnly = true)
    public ReceiptDto getReceiptByReceiptNo(String receiptNo) {
        Payment payment = paymentRepository.findByReceiptNoAndIsDeleted(receiptNo.trim(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបង្កាន់ដៃលេខ " + receiptNo));

        Invoice invoice = payment.getInvoice();
        BigDecimal previousPaid = invoice.getPaidAmount().subtract(payment.getAmount());
        if (previousPaid.compareTo(BigDecimal.ZERO) < 0) {
            previousPaid = BigDecimal.ZERO;
        }

        return buildReceiptDto(payment, invoice, previousPaid, invoice.getBalanceAmount());
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getAllPayments() {
        return paymentRepository.findAllActive().stream()
                .map(this::toPaymentDto)
                .collect(Collectors.toList());
    }

    // ==========================================
    // ៤. របាយការណ៍បង់ប្រាក់សិស្ស (Student Financial Statement)
    // ==========================================
    @Transactional(readOnly = true)
    public StudentStatementDto getStudentStatement(Long studentId) {
        Student student = studentRepository.findByIdAndIsDeleted(studentId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្ស ID " + studentId));

        StudentStatementDto statement = new StudentStatementDto();
        statement.setStudentId(student.getId());
        statement.setStudentCode(student.getCode());
        statement.setStudentNameKm(student.getNameKm());
        statement.setStudentNameEn(student.getNameEn());

        Enrollment activeEnrollment = enrollmentRepository
                .findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(student.getId(), "ACTIVE", 0)
                .orElse(null);
        if (activeEnrollment != null && activeEnrollment.getSchoolClass() != null) {
            statement.setClassName(activeEnrollment.getSchoolClass().getName());
        }

        List<InvoiceDto> invoices = invoiceService.getInvoicesByStudentId(student.getId());
        statement.setInvoices(invoices);

        List<Payment> payments = paymentRepository.findByStudentId(student.getId());
        statement.setPayments(payments.stream().map(this::toPaymentDto).collect(Collectors.toList()));

        BigDecimal totalInvoiced = invoices.stream()
                .filter(i -> !"CANCELLED".equals(i.getStatus()))
                .map(InvoiceDto::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = invoices.stream()
                .filter(i -> !"CANCELLED".equals(i.getStatus()))
                .map(InvoiceDto::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal currentBalance = totalInvoiced.subtract(totalPaid);

        statement.setTotalInvoiced(totalInvoiced);
        statement.setTotalPaid(totalPaid);
        statement.setCurrentBalance(currentBalance);

        return statement;
    }

    // Helper mapping for Receipt
    private ReceiptDto buildReceiptDto(Payment payment, Invoice invoice, BigDecimal previousPaid, BigDecimal remainingBalance) {
        ReceiptDto dto = new ReceiptDto();
        dto.setReceiptNo(payment.getReceiptNo());
        dto.setInvoiceNo(invoice.getInvoiceNo());

        // School Info
        SchoolInfo school = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0).orElse(null);
        if (school != null) {
            dto.setSchoolNameKm(school.getNameKm());
            dto.setSchoolPhone(school.getPhone());
            dto.setSchoolAddress(school.getAddress());
        } else {
            dto.setSchoolNameKm("សាលារៀន ជំនាន់ថ្មី");
            dto.setSchoolPhone("012 345 678");
            dto.setSchoolAddress("រាជធានីភ្នំពេញ");
        }

        // Student Info
        if (invoice.getEnrollment() != null && invoice.getEnrollment().getStudent() != null) {
            Student st = invoice.getEnrollment().getStudent();
            dto.setStudentCode(st.getCode());
            dto.setStudentNameKm(st.getNameKm());
            dto.setStudentNameEn(st.getNameEn());
        }
        if (invoice.getEnrollment() != null && invoice.getEnrollment().getSchoolClass() != null) {
            dto.setClassName(invoice.getEnrollment().getSchoolClass().getName());
        }

        dto.setPaidAt(payment.getPaidAt());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setAmountPaid(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setExchangeRate(payment.getExchangeRate());
        dto.setAmountKhr(payment.getAmountKhr());

        dto.setInvoiceTotal(invoice.getTotalAmount());
        dto.setPreviousPaid(previousPaid);
        dto.setRemainingBalance(remainingBalance);

        if (payment.getReceivedBy() != null) {
            dto.setReceivedByName(payment.getReceivedBy().getFullNameKh());
        }
        dto.setNote(payment.getNote());

        // Invoice Lines
        if (invoice.getLines() != null) {
            dto.setInvoiceLines(invoice.getLines().stream().filter(l -> l.getIsDeleted() == 0).map(l -> {
                InvoiceLineDto ld = new InvoiceLineDto();
                ld.setId(l.getId());
                ld.setDescription(l.getDescription());
                ld.setQuantity(l.getQuantity());
                ld.setUnitPrice(l.getUnitPrice());
                ld.setAmount(l.getAmount());
                ld.setCurrency(l.getCurrency());
                return ld;
            }).collect(Collectors.toList()));
        }

        return dto;
    }

    public PaymentDto toPaymentDto(Payment p) {
        PaymentDto dto = new PaymentDto();
        dto.setId(p.getId());
        dto.setReceiptNo(p.getReceiptNo());
        if (p.getInvoice() != null) {
            dto.setInvoiceId(p.getInvoice().getId());
            dto.setInvoiceNo(p.getInvoice().getInvoiceNo());
            if (p.getInvoice().getEnrollment() != null && p.getInvoice().getEnrollment().getStudent() != null) {
                dto.setStudentNameKm(p.getInvoice().getEnrollment().getStudent().getNameKm());
                dto.setStudentCode(p.getInvoice().getEnrollment().getStudent().getCode());
            }
            if (p.getInvoice().getEnrollment() != null && p.getInvoice().getEnrollment().getSchoolClass() != null) {
                dto.setClassName(p.getInvoice().getEnrollment().getSchoolClass().getName());
            }
        }
        dto.setAmount(p.getAmount());
        dto.setCurrency(p.getCurrency());
        dto.setExchangeRate(p.getExchangeRate());
        dto.setAmountKhr(p.getAmountKhr());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setPaidAt(p.getPaidAt());
        if (p.getReceivedBy() != null) {
            dto.setReceivedByName(p.getReceivedBy().getFullNameKh());
        }
        dto.setNote(p.getNote());
        return dto;
    }
}
