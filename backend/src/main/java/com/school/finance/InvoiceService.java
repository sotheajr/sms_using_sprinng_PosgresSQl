package com.school.finance;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.finance.dto.*;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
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
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final FeeItemRepository feeItemRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AuditLogService auditLogService;
    private final com.school.transport.BusAssignmentRepository busAssignmentRepository;
    private final com.school.daycare.DaycareEnrollmentRepository daycareEnrollmentRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoiceLineRepository invoiceLineRepository,
            FeeItemRepository feeItemRepository,
            DiscountRuleRepository discountRuleRepository,
            EnrollmentRepository enrollmentRepository,
            AcademicYearRepository academicYearRepository,
            SchoolClassRepository schoolClassRepository,
            AuditLogService auditLogService,
            com.school.transport.BusAssignmentRepository busAssignmentRepository,
            com.school.daycare.DaycareEnrollmentRepository daycareEnrollmentRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.feeItemRepository = feeItemRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.academicYearRepository = academicYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.auditLogService = auditLogService;
        this.busAssignmentRepository = busAssignmentRepository;
        this.daycareEnrollmentRepository = daycareEnrollmentRepository;
    }

    // ==========================================
    // បង្កើតលេខវិក្កយបត្រ (Generate Invoice No)
    // ==========================================
    public synchronized String generateInvoiceNo(String billingMonth) {
        String monthPrefix = billingMonth != null ? billingMonth.replace("-", "") : LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        long nextSeq = 1L;
        try {
            Long seq = invoiceRepository.getNextInvoiceSeq();
            if (seq != null) {
                nextSeq = seq;
            }
        } catch (Exception e) {
            nextSeq = invoiceRepository.countByIsDeleted(0) + 1;
        }
        return String.format("INV-%s-%04d", monthPrefix, nextSeq);
    }

    // ==========================================
    // ១. បង្កើតវិក្កយបត្រទោល (Create Single Invoice)
    // ==========================================
    public InvoiceDto createInvoice(CreateInvoiceRequest req, SysUser user) {
        Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(req.getEnrollmentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះ ID " + req.getEnrollmentId()));

        AcademicYear academicYear = academicYearRepository.findByIdAndIsDeleted(req.getAcademicYearId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សា ID " + req.getAcademicYearId()));

        // Rule: No duplicate invoice for same student + billing month
        Optional<Invoice> existing = invoiceRepository.findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(
                enrollment.getId(), req.getBillingMonth(), 0, "CANCELLED"
        );
        if (existing.isPresent()) {
            throw new BadRequestException(String.format(
                    "សិស្ស '%s' មានវិក្កយបត្រសកម្មរួចហើយ (%s) សម្រាប់ខែ %s មិនអាចបង្កើតស្ទួនបានឡើយ!",
                    enrollment.getStudent().getNameKm(), existing.get().getInvoiceNo(), req.getBillingMonth()
            ));
        }

        List<FeeItem> feeItems = feeItemRepository.findAllById(req.getFeeItemIds())
                .stream().filter(f -> f.getIsDeleted() == 0).collect(Collectors.toList());
        if (feeItems.isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសមុខទំនិញ/សេវាកម្មយ៉ាងហោចមួយ!");
        }

        DiscountRule discount = null;
        if (req.getDiscountId() != null) {
            discount = discountRuleRepository.findById(req.getDiscountId())
                    .filter(d -> d.getIsDeleted() == 0).orElse(null);
        }

        Invoice invoice = buildAndSaveInvoice(enrollment, academicYear, req.getBillingMonth(),
                req.getIssueDate(), req.getDueDate(), feeItems, discount, user);

        return toInvoiceDto(invoice);
    }

    // ==========================================
    // ២. បង្កើតវិក្កយបត្រទាំងថ្នាក់ (Bulk Generate Invoices per Class & Month)
    // Rule: Duplicate prevention per student + period
    // ==========================================
    public BulkGenerateInvoicesResultDto bulkGenerateInvoices(BulkGenerateInvoicesRequest req, SysUser user) {
        SchoolClass schoolClass = schoolClassRepository.findById(req.getClassId())
                .filter(c -> c.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID " + req.getClassId()));

        AcademicYear academicYear = academicYearRepository.findByIdAndIsDeleted(req.getAcademicYearId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សា ID " + req.getAcademicYearId()));

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(
                schoolClass.getId(), "ACTIVE", 0
        );

        if (enrollments.isEmpty()) {
            throw new BadRequestException("គ្មានសិស្សសកម្មក្នុងថ្នាក់ " + schoolClass.getName() + " សម្រាប់ចេញវិក្កយបត្រឡើយ!");
        }

        // Determine fee items
        List<FeeItem> feeItems;
        if (req.getFeeItemIds() != null && !req.getFeeItemIds().isEmpty()) {
            feeItems = feeItemRepository.findAllById(req.getFeeItemIds())
                    .stream().filter(f -> f.getIsDeleted() == 0).collect(Collectors.toList());
        } else {
            // Default: applicable fees for grade
            Long gradeId = schoolClass.getGrade() != null ? schoolClass.getGrade().getId() : null;
            feeItems = feeItemRepository.findApplicableFeesForGrade(gradeId);
        }

        if (feeItems.isEmpty()) {
            throw new BadRequestException("គ្មានមុខទំនិញ/ថ្លៃសិក្សាដែលត្រូវអនុវត្តសម្រាប់ថ្នាក់នេះឡើយ!");
        }

        BulkGenerateInvoicesResultDto result = new BulkGenerateInvoicesResultDto();

        for (Enrollment enrollment : enrollments) {
            // Check duplicate rule: no duplicate active invoice for same student + billing month
            Optional<Invoice> existing = invoiceRepository.findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(
                    enrollment.getId(), req.getBillingMonth(), 0, "CANCELLED"
            );

            if (existing.isPresent()) {
                result.setSkippedCount(result.getSkippedCount() + 1);
                result.getSkippedStudentNames().add(enrollment.getStudent().getNameKm() + " (" + existing.get().getInvoiceNo() + ")");
                continue;
            }

            Invoice invoice = buildAndSaveInvoice(
                    enrollment,
                    academicYear,
                    req.getBillingMonth(),
                    req.getIssueDate(),
                    req.getDueDate(),
                    feeItems,
                    null, // No default discount for bulk, or customize per student later
                    user
            );

            result.setGeneratedCount(result.getGeneratedCount() + 1);
            result.getGeneratedInvoiceNos().add(invoice.getInvoiceNo());
        }

        String msg = String.format("បង្កើតវិក្កយបត្របានជោគជ័យចំនួន %d សន្លឹក (រំលងស្ទួន៖ %d នាក់) សម្រាប់ថ្នាក់ %s ខែ %s",
                result.getGeneratedCount(), result.getSkippedCount(), schoolClass.getName(), req.getBillingMonth());
        result.setMessage(msg);
        return result;
    }

    private Invoice buildAndSaveInvoice(
            Enrollment enrollment,
            AcademicYear academicYear,
            String billingMonth,
            LocalDate issueDate,
            LocalDate dueDate,
            List<FeeItem> feeItems,
            DiscountRule discount,
            SysUser user
    ) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(generateInvoiceNo(billingMonth));
        invoice.setEnrollment(enrollment);
        invoice.setAcademicYear(academicYear);
        invoice.setBillingMonth(billingMonth);
        invoice.setIssueDate(issueDate != null ? issueDate : LocalDate.now());
        invoice.setDueDate(dueDate != null ? dueDate : LocalDate.now().plusDays(15));
        invoice.setCurrency("USD");
        invoice.setStatus("UNPAID");
        invoice.setBranchId(enrollment.getBranchId() != null ? enrollment.getBranchId() : 1L);
        invoice.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
        invoice.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        BigDecimal subtotal = BigDecimal.ZERO;

        for (FeeItem item : feeItems) {
            InvoiceLine line = new InvoiceLine();
            line.setFeeItem(item);
            line.setServiceType(item.getFeeType());
            line.setDescription(item.getNameKm());
            line.setQuantity(BigDecimal.ONE);
            line.setUnitPrice(item.getAmount());
            line.setAmount(item.getAmount());
            line.setCurrency(item.getCurrency());
            invoice.addLine(line);

            subtotal = subtotal.add(item.getAmount());
        }

        // Step 11 Integration: active bus and day care enrollments automatically add INVOICE_LINE rows
        if (billingMonth != null && !billingMonth.trim().isEmpty() && enrollment.getStudent() != null) {
            try {
                java.time.YearMonth ym = java.time.YearMonth.parse(billingMonth);
                LocalDate monthStart = ym.atDay(1);
                LocalDate monthEnd = ym.atEndOfMonth();
                Long studentId = enrollment.getStudent().getId();

                // 1. Active Bus Assignment
                if (busAssignmentRepository != null) {
                    Optional<com.school.transport.BusAssignment> activeBus =
                            busAssignmentRepository.findActiveForStudentInMonth(studentId, monthStart, monthEnd);
                    if (activeBus.isPresent()) {
                        com.school.transport.BusAssignment bus = activeBus.get();
                        InvoiceLine busLine = new InvoiceLine();
                        busLine.setServiceType("BUS");
                        busLine.setReferenceId(bus.getId());
                        String stopDesc = bus.getStop() != null ? " - " + bus.getStop().getName() : "";
                        busLine.setDescription("សេវាដឹកជញ្ជូនរថយន្តក្រុង (" + bus.getRoute().getName() + stopDesc + ")");
                        busLine.setQuantity(BigDecimal.ONE);
                        busLine.setUnitPrice(bus.getRoute().getMonthlyFee());
                        busLine.setAmount(bus.getRoute().getMonthlyFee());
                        busLine.setCurrency("USD");
                        busLine.setBranchId(invoice.getBranchId());
                        invoice.addLine(busLine);
                        subtotal = subtotal.add(bus.getRoute().getMonthlyFee());
                    }
                }

                // 2. Active Day Care Enrollment
                if (daycareEnrollmentRepository != null) {
                    Optional<com.school.daycare.DaycareEnrollment> activeDaycare =
                            daycareEnrollmentRepository.findActiveForStudentInMonth(studentId, monthStart, monthEnd);
                    if (activeDaycare.isPresent()) {
                        com.school.daycare.DaycareEnrollment daycare = activeDaycare.get();
                        InvoiceLine daycareLine = new InvoiceLine();
                        daycareLine.setServiceType("DAYCARE");
                        daycareLine.setReferenceId(daycare.getId());
                        String careTypeKh = "DAY".equalsIgnoreCase(daycare.getCareType()) ? "ពេលថ្ងៃ (Day)" : "ស្នាក់នៅយប់ (Overnight)";
                        daycareLine.setDescription("សេវាថែទាំកុមារ Day Care (" + careTypeKh + ")");
                        daycareLine.setQuantity(BigDecimal.ONE);
                        daycareLine.setUnitPrice(daycare.getMonthlyFee());
                        daycareLine.setAmount(daycare.getMonthlyFee());
                        daycareLine.setCurrency("USD");
                        daycareLine.setBranchId(invoice.getBranchId());
                        invoice.addLine(daycareLine);
                        subtotal = subtotal.add(daycare.getMonthlyFee());
                    }
                }
            } catch (Exception e) {
                // Ignore parse errors or proceed with standard fees
            }
        }

        invoice.setSubtotal(subtotal);

        // Apply discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (discount != null) {
            invoice.setDiscount(discount);
            if ("PERCENT".equalsIgnoreCase(discount.getDiscountType())) {
                discountAmount = subtotal.multiply(discount.getDiscountValue())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            } else {
                discountAmount = discount.getDiscountValue();
            }
            if (discountAmount.compareTo(subtotal) > 0) {
                discountAmount = subtotal;
            }
        }
        invoice.setDiscountAmount(discountAmount);

        BigDecimal total = subtotal.subtract(discountAmount);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setBalanceAmount(total);

        return invoiceRepository.save(invoice);
    }

    // ==========================================
    // ៣. លុបចោលវិក្កយបត្រ (Cancel Invoice with Reason & Audit Log)
    // ==========================================
    public InvoiceDto cancelInvoice(Long invoiceId, CancelInvoiceRequest req, SysUser user) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រ ID " + invoiceId));

        if ("CANCELLED".equals(invoice.getStatus())) {
            throw new BadRequestException("វិក្កយបត្រនេះត្រូវបានលុបចោលរួចរាល់ហើយ!");
        }

        if (invoice.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException(String.format(
                    "មិនអាចលុបចោលវិក្កយបត្រ %s ដែលមានការបង់ប្រាក់រួចហើយ ($%.2f) បានឡើយ!",
                    invoice.getInvoiceNo(), invoice.getPaidAmount()
            ));
        }

        if (req.getReason() == null || req.getReason().trim().isEmpty()) {
            throw new BadRequestException("សូមបញ្ជាក់មូលហេតុច្បាស់លាស់ក្នុងការលុបចោលវិក្កយបត្រ!");
        }

        String oldStatus = invoice.getStatus();
        invoice.setStatus("CANCELLED");
        invoice.setCancellationReason(req.getReason().trim());
        invoice.setCancelledBy(user);
        invoice.setCancelledAt(LocalDateTime.now());
        invoice.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        invoice = invoiceRepository.save(invoice);

        // Write to AUDIT_LOG
        auditLogService.record(
                "CANCEL_INVOICE",
                "INVOICE",
                invoice.getId().toString(),
                "លុបចោលវិក្កយបត្រលេខ " + invoice.getInvoiceNo() + " មូលហេតុ៖ " + req.getReason().trim(),
                oldStatus,
                "CANCELLED",
                user != null ? user.getUsername() : "SYSTEM",
                null,
                invoice.getBranchId()
        );

        return toInvoiceDto(invoice);
    }

    // ==========================================
    // ៤. សាកសួរវិក្កយបត្រ (Queries)
    // ==========================================
    @Transactional(readOnly = true)
    public List<InvoiceDto> getInvoices(Long classId, String billingMonth, String status, Boolean overdueOnly) {
        List<Invoice> invoices;
        if (classId != null && billingMonth != null) {
            invoices = invoiceRepository.findByClassIdAndBillingMonth(classId, billingMonth);
        } else if (Boolean.TRUE.equals(overdueOnly)) {
            invoices = invoiceRepository.findOverdueInvoices(LocalDate.now());
        } else {
            invoices = invoiceRepository.findAllActive();
        }

        LocalDate now = LocalDate.now();
        return invoices.stream()
                .filter(i -> status == null || status.trim().isEmpty() || status.equalsIgnoreCase(i.getStatus()))
                .map(this::toInvoiceDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InvoiceDto getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រ ID " + id));
        return toInvoiceDto(invoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceDto> getInvoicesByStudentId(Long studentId) {
        return invoiceRepository.findByStudentId(studentId)
                .stream().map(this::toInvoiceDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InvoiceDto> getOutstandingInvoicesByStudentId(Long studentId) {
        return invoiceRepository.findOutstandingByStudentId(studentId)
                .stream().map(this::toInvoiceDto).collect(Collectors.toList());
    }

    // Helper mapping
    public InvoiceDto toInvoiceDto(Invoice i) {
        InvoiceDto dto = new InvoiceDto();
        dto.setId(i.getId());
        dto.setInvoiceNo(i.getInvoiceNo());
        if (i.getEnrollment() != null) {
            dto.setEnrollmentId(i.getEnrollment().getId());
            if (i.getEnrollment().getStudent() != null) {
                dto.setStudentId(i.getEnrollment().getStudent().getId());
                dto.setStudentCode(i.getEnrollment().getStudent().getCode());
                dto.setStudentNameKm(i.getEnrollment().getStudent().getNameKm());
                dto.setStudentNameEn(i.getEnrollment().getStudent().getNameEn());
                dto.setStudentGender(i.getEnrollment().getStudent().getGender());
            }
            if (i.getEnrollment().getSchoolClass() != null) {
                dto.setClassId(i.getEnrollment().getSchoolClass().getId());
                dto.setClassName(i.getEnrollment().getSchoolClass().getName());
            }
        }
        if (i.getAcademicYear() != null) {
            dto.setAcademicYearId(i.getAcademicYear().getId());
            dto.setAcademicYearName(i.getAcademicYear().getName());
        }
        dto.setBillingMonth(i.getBillingMonth());
        dto.setIssueDate(i.getIssueDate());
        dto.setDueDate(i.getDueDate());
        dto.setSubtotal(i.getSubtotal());
        if (i.getDiscount() != null) {
            dto.setDiscountId(i.getDiscount().getId());
            dto.setDiscountName(i.getDiscount().getName());
        }
        dto.setDiscountAmount(i.getDiscountAmount());
        dto.setTotalAmount(i.getTotalAmount());
        dto.setPaidAmount(i.getPaidAmount());
        dto.setBalanceAmount(i.getBalanceAmount());
        dto.setCurrency(i.getCurrency());
        dto.setStatus(i.getStatus());
        dto.setCancellationReason(i.getCancellationReason());
        if (i.getCancelledBy() != null) {
            dto.setCancelledByName(i.getCancelledBy().getFullNameKh());
        }
        dto.setCancelledAt(i.getCancelledAt());

        // Check if overdue: dueDate < today and status is UNPAID or PARTIAL
        boolean overdue = i.getDueDate() != null && i.getDueDate().isBefore(LocalDate.now())
                && ("UNPAID".equals(i.getStatus()) || "PARTIAL".equals(i.getStatus()));
        dto.setOverdue(overdue);

        // Map lines
        if (i.getLines() != null) {
            dto.setLines(i.getLines().stream().filter(l -> l.getIsDeleted() == 0).map(l -> {
                InvoiceLineDto ld = new InvoiceLineDto();
                ld.setId(l.getId());
                if (l.getFeeItem() != null) {
                    ld.setFeeItemId(l.getFeeItem().getId());
                    ld.setFeeItemCode(l.getFeeItem().getCode());
                }
                ld.setServiceType(l.getServiceType());
                ld.setReferenceId(l.getReferenceId());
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
}
