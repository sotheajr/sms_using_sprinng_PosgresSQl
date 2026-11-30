package com.school.rules;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacher;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.schoolclass.SchoolClassService;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectGradeRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.finance.FeeService;
import com.school.finance.Invoice;
import com.school.finance.InvoiceRepository;
import com.school.finance.InvoiceService;
import com.school.finance.Payment;
import com.school.finance.PaymentRepository;
import com.school.finance.PaymentService;
import com.school.finance.dto.CreatePaymentRequest;
import com.school.finance.dto.ExchangeRateDto;
import com.school.finance.dto.ReceiptDto;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.inventory.Item;
import com.school.inventory.ItemRepository;
import com.school.inventory.StockMovementRepository;
import com.school.pos.CashShift;
import com.school.pos.CashShiftRepository;
import com.school.pos.PosSale;
import com.school.pos.PosSaleLineRepository;
import com.school.pos.PosSaleRepository;
import com.school.pos.PosService;
import com.school.pos.dto.CreatePosSaleLineRequest;
import com.school.pos.dto.CreatePosSaleRequest;
import com.school.pos.dto.PosSaleDto;
import com.school.promotion.CreatePromotionBatchRequest;
import com.school.promotion.PromotionBatch;
import com.school.promotion.PromotionBatchDto;
import com.school.promotion.PromotionBatchRepository;
import com.school.promotion.PromotionItem;
import com.school.promotion.PromotionItemRepository;
import com.school.promotion.PromotionService;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import com.school.score.GradingScaleRepository;
import com.school.score.HonorRollRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.score.Score;
import com.school.score.ScoreLockRepository;
import com.school.score.ScoreRepository;
import com.school.score.ScoreService;
import com.school.score.dto.ClassResultSheetDto;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.timetable.HolidayHookService;
import com.school.timetable.TimeSlot;
import com.school.timetable.TimeSlotRepository;
import com.school.timetable.TimetableEntry;
import com.school.timetable.TimetableEntryRepository;
import com.school.timetable.TimetableService;
import com.school.timetable.dto.CreateTimetableEntryRequest;
import com.school.user.SysUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for the 5 Key Business Rules required by Step 16:
 * 1. Timetable Conflict: Teacher double-booking & Room double-booking prevention.
 * 2. Rank with Ties: Equal total scores receive identical rank with standard competition skip.
 * 3. Invoice/Payment Balance: Cannot exceed balance, partial payment updates balance, full sets PAID.
 * 4. Stock Transaction: Atomic deduction, cannot go negative.
 * 5. Promotion Decision: Pass mark threshold (>= pass mark -> PROMOTE, or GRADUATE if final grade, else RETAIN).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class KeyRulesUnitTest {

    // =========================================================================
    // RULE 1: Timetable Conflict Check
    // =========================================================================
    @Nested
    @DisplayName("Rule 1: Timetable Conflict Check")
    class TimetableConflictRuleTests {

        @Mock private TimetableEntryRepository timetableEntryRepository;
        @Mock private SchoolClassRepository schoolClassRepository;
        @Mock private TimeSlotRepository timeSlotRepository;
        @Mock private SubjectRepository subjectRepository;
        @Mock private StaffRepository staffRepository;
        @Mock private RoomRepository roomRepository;
        @Mock private AcademicYearRepository academicYearRepository;
        @Mock private ClassSubjectTeacherRepository classSubjectTeacherRepository;
        @Mock private HolidayHookService holidayHookService;

        @InjectMocks
        private TimetableService timetableService;

        @Test
        @DisplayName("1.1 Teacher double-booking conflict throws BadRequestException")
        void shouldRejectWhenTeacherDoubleBooked() {
            Long classId = 1L;
            Long slotId = 2L;
            Long subjectId = 3L;
            Long teacherId = 4L;

            SchoolClass sc = new SchoolClass();
            sc.setId(classId);
            sc.setName("ថ្នាក់ទី ៧ ក");

            TimeSlot slot = new TimeSlot();
            slot.setId(slotId);
            slot.setName("ម៉ោងទី ១ (07:00 - 07:50)");
            slot.setIsBreak(0);

            Subject subject = new Subject();
            subject.setId(subjectId);
            subject.setNameKm("គណិតវិទ្យា");

            Staff teacher = new Staff();
            teacher.setId(teacherId);
            teacher.setNameKm("លោកគ្រូ សុខ");
            teacher.setPosition("TEACHER");
            teacher.setStatus("ACTIVE");

            ClassSubjectTeacher cst = new ClassSubjectTeacher();
            cst.setSchoolClass(sc);
            cst.setSubject(subject);
            cst.setTeacher(teacher);
            cst.setHoursPerWeek(BigDecimal.valueOf(4.0));

            when(schoolClassRepository.findByIdAndIsDeleted(classId, 0)).thenReturn(Optional.of(sc));
            when(timeSlotRepository.findByIdAndIsDeleted(slotId, 0)).thenReturn(Optional.of(slot));
            when(subjectRepository.findByIdAndIsDeleted(subjectId, 0)).thenReturn(Optional.of(subject));
            when(staffRepository.findByIdAndIsDeleted(teacherId, 0)).thenReturn(Optional.of(teacher));
            when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(classId, subjectId, 0))
                    .thenReturn(Optional.of(cst));

            // Existing conflicting entry for the teacher in another class
            SchoolClass otherClass = new SchoolClass();
            otherClass.setId(99L);
            otherClass.setName("ថ្នាក់ទី ៨ ខ");

            TimetableEntry existingEntry = new TimetableEntry();
            existingEntry.setId(101L);
            existingEntry.setSchoolClass(otherClass);
            existingEntry.setTeacher(teacher);
            existingEntry.setTimeSlot(slot);
            existingEntry.setDayOfWeek("MONDAY");

            when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
                    teacherId, "MONDAY", slotId, 0)).thenReturn(Optional.of(existingEntry));

            CreateTimetableEntryRequest req = new CreateTimetableEntryRequest();
            req.setClassId(classId);
            req.setTimeSlotId(slotId);
            req.setSubjectId(subjectId);
            req.setTeacherId(teacherId);
            req.setDayOfWeek("MONDAY");

            BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(req));
            assertTrue(ex.getMessage().contains("មានម៉ោងបង្រៀននៅថ្នាក់"));
            verify(timetableEntryRepository, never()).save(any());
        }

        @Test
        @DisplayName("1.2 Room double-booking conflict throws BadRequestException")
        void shouldRejectWhenRoomDoubleBooked() {
            Long classId = 1L;
            Long slotId = 2L;
            Long subjectId = 3L;
            Long teacherId = 4L;
            Long roomId = 5L;

            SchoolClass sc = new SchoolClass();
            sc.setId(classId);
            sc.setName("ថ្នាក់ទី ៧ ក");

            TimeSlot slot = new TimeSlot();
            slot.setId(slotId);
            slot.setName("ម៉ោងទី ១ (07:00 - 07:50)");
            slot.setIsBreak(0);

            Subject subject = new Subject();
            subject.setId(subjectId);
            subject.setNameKm("រូបវិទ្យា");

            Staff teacher = new Staff();
            teacher.setId(teacherId);
            teacher.setNameKm("អ្នកគ្រូ ចាន់");
            teacher.setPosition("TEACHER");
            teacher.setStatus("ACTIVE");

            Room room = new Room();
            room.setId(roomId);
            room.setName("បន្ទប់ពិសោធន៍ ១០១");

            ClassSubjectTeacher cst = new ClassSubjectTeacher();
            cst.setSchoolClass(sc);
            cst.setSubject(subject);
            cst.setTeacher(teacher);
            cst.setHoursPerWeek(BigDecimal.valueOf(2.0));

            when(schoolClassRepository.findByIdAndIsDeleted(classId, 0)).thenReturn(Optional.of(sc));
            when(timeSlotRepository.findByIdAndIsDeleted(slotId, 0)).thenReturn(Optional.of(slot));
            when(subjectRepository.findByIdAndIsDeleted(subjectId, 0)).thenReturn(Optional.of(subject));
            when(staffRepository.findByIdAndIsDeleted(teacherId, 0)).thenReturn(Optional.of(teacher));
            when(roomRepository.findByIdAndIsDeleted(roomId, 0)).thenReturn(Optional.of(room));
            when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(classId, subjectId, 0))
                    .thenReturn(Optional.of(cst));

            // Teacher is free
            when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
                    teacherId, "TUESDAY", slotId, 0)).thenReturn(Optional.empty());

            // But room is occupied
            SchoolClass occupiedBy = new SchoolClass();
            occupiedBy.setId(88L);
            occupiedBy.setName("ថ្នាក់ទី ១២ ក");

            TimetableEntry roomEntry = new TimetableEntry();
            roomEntry.setId(202L);
            roomEntry.setSchoolClass(occupiedBy);
            roomEntry.setRoom(room);
            roomEntry.setTimeSlot(slot);
            roomEntry.setDayOfWeek("TUESDAY");

            when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
                    roomId, "TUESDAY", slotId, 0)).thenReturn(Optional.of(roomEntry));

            CreateTimetableEntryRequest req = new CreateTimetableEntryRequest();
            req.setClassId(classId);
            req.setTimeSlotId(slotId);
            req.setSubjectId(subjectId);
            req.setTeacherId(teacherId);
            req.setRoomId(roomId);
            req.setDayOfWeek("TUESDAY");

            BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(req));
            assertTrue(ex.getMessage().contains("ត្រូវបានប្រើប្រាស់ដោយថ្នាក់"));
            verify(timetableEntryRepository, never()).save(any());
        }
    }

    // =========================================================================
    // RULE 2: Rank with Ties
    // =========================================================================
    @Nested
    @DisplayName("Rule 2: Rank with Ties")
    class RankWithTiesRuleTests {

        @Mock private ExamRepository examRepository;
        @Mock private SchoolClassRepository schoolClassRepository;
        @Mock private SubjectRepository subjectRepository;
        @Mock private EnrollmentRepository enrollmentRepository;
        @Mock private ScoreRepository scoreRepository;
        @Mock private ScoreLockRepository scoreLockRepository;
        @Mock private ResultSummaryRepository resultSummaryRepository;
        @Mock private ClassSubjectTeacherRepository classSubjectTeacherRepository;
        @Mock private SubjectGradeRepository subjectGradeRepository;
        @Mock private GradingScaleRepository gradingScaleRepository;
        @Mock private HonorRollRepository honorRollRepository;
        @Mock private AuditLogService auditLogService;

        @InjectMocks
        private ScoreService scoreService;

        @Test
        @DisplayName("2.1 Equal totals get identical rank, next rank uses standard competition ranking")
        void shouldAssignSameRankForEqualScores() {
            Long examId = 1L;
            Long classId = 10L;

            Exam exam = new Exam();
            exam.setId(examId);
            exam.setName("ប្រឡងប្រចាំខែមករា");

            SchoolClass sc = new SchoolClass();
            sc.setId(classId);
            sc.setName("ថ្នាក់ទី ៧ ក");

            Subject math = new Subject();
            math.setId(101L);
            math.setNameKm("គណិតវិទ្យា");
            math.setCoefficient(BigDecimal.valueOf(2.0));
            math.setMaxScore(BigDecimal.valueOf(100.0));

            ClassSubjectTeacher cst = new ClassSubjectTeacher();
            cst.setSchoolClass(sc);
            cst.setSubject(math);

            // Three students: Student A and Student B have same score 90, Student C has score 80
            Student s1 = new Student(); s1.setId(1L); s1.setCode("STU001"); s1.setNameKm("សិស្ស ក");
            Student s2 = new Student(); s2.setId(2L); s2.setCode("STU002"); s2.setNameKm("សិស្ស ខ");
            Student s3 = new Student(); s3.setId(3L); s3.setCode("STU003"); s3.setNameKm("សិស្ស គ");

            Enrollment e1 = new Enrollment(); e1.setId(11L); e1.setStudent(s1); e1.setSchoolClass(sc);
            Enrollment e2 = new Enrollment(); e2.setId(12L); e2.setStudent(s2); e2.setSchoolClass(sc);
            Enrollment e3 = new Enrollment(); e3.setId(13L); e3.setStudent(s3); e3.setSchoolClass(sc);

            List<Enrollment> enrollments = List.of(e1, e2, e3);

            Score scoreA = new Score(exam, e1, math, BigDecimal.valueOf(90.0));
            Score scoreB = new Score(exam, e2, math, BigDecimal.valueOf(90.0));
            Score scoreC = new Score(exam, e3, math, BigDecimal.valueOf(80.0));
            List<Score> scores = List.of(scoreA, scoreB, scoreC);

            when(examRepository.findByIdAndIsDeleted(examId, 0)).thenReturn(Optional.of(exam));
            when(schoolClassRepository.findByIdAndIsDeleted(classId, 0)).thenReturn(Optional.of(sc));
            when(classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(classId, 0)).thenReturn(List.of(cst));
            when(enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0)).thenReturn(enrollments);
            when(scoreRepository.findByExamIdAndClassId(examId, classId)).thenReturn(scores);
            List<ResultSummary> savedSummaries = new ArrayList<>();
            when(resultSummaryRepository.save(any(ResultSummary.class))).thenAnswer(i -> {
                ResultSummary rs = i.getArgument(0);
                savedSummaries.add(rs);
                return rs;
            });
            when(resultSummaryRepository.findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(examId, classId, 0))
                    .thenAnswer(i -> savedSummaries);

            ClassResultSheetDto sheet = scoreService.computeResults(examId, classId, "TESTER");

            assertNotNull(sheet);
            assertEquals(3, sheet.getRows().size());

            // Sorted descending: Row 0 and Row 1 both scored 180 (90*2), Row 2 scored 160 (80*2)
            var rowA = sheet.getRows().get(0);
            var rowB = sheet.getRows().get(1);
            var rowC = sheet.getRows().get(2);

            assertEquals(0, BigDecimal.valueOf(180.0).compareTo(rowA.getTotalScore()));
            assertEquals(0, BigDecimal.valueOf(180.0).compareTo(rowB.getTotalScore()));
            assertEquals(0, BigDecimal.valueOf(160.0).compareTo(rowC.getTotalScore()));

            // Ties check: Both student A and student B must have rank 1
            assertEquals(1, rowA.getRankPosition());
            assertEquals(1, rowB.getRankPosition());

            // Standard competition ranking: Third student must have rank 3 (not 2)
            assertEquals(3, rowC.getRankPosition());
        }
    }

    // =========================================================================
    // RULE 3: Invoice & Payment Balance
    // =========================================================================
    @Nested
    @DisplayName("Rule 3: Invoice & Payment Balance Validation")
    class InvoicePaymentBalanceRuleTests {

        @Mock private PaymentRepository paymentRepository;
        @Mock private InvoiceRepository invoiceRepository;
        @Mock private FeeService feeService;
        @Mock private InvoiceService invoiceService;
        @Mock private StudentRepository studentRepository;
        @Mock private EnrollmentRepository enrollmentRepository;
        @Mock private SchoolInfoRepository schoolInfoRepository;

        @InjectMocks
        private PaymentService paymentService;

        @Test
        @DisplayName("3.1 Payment exceeding balance is rejected with BadRequestException")
        void shouldRejectPaymentExceedingBalance() {
            Invoice invoice = new Invoice();
            invoice.setId(100L);
            invoice.setInvoiceNo("INV-2026-001");
            invoice.setTotalAmount(new BigDecimal("100.00"));
            invoice.setPaidAmount(new BigDecimal("20.00"));
            invoice.setBalanceAmount(new BigDecimal("80.00"));
            invoice.setStatus("PARTIAL");
            invoice.setIsDeleted(0);

            when(invoiceRepository.findById(100L)).thenReturn(Optional.of(invoice));

            CreatePaymentRequest req = new CreatePaymentRequest();
            req.setInvoiceId(100L);
            req.setAmount(new BigDecimal("85.00")); // Exceeds balance of 80.00
            req.setPaymentMethod("CASH");

            SysUser user = new SysUser();
            user.setUsername("cashier1");

            BadRequestException ex = assertThrows(BadRequestException.class, () -> paymentService.processPayment(req, user));
            assertTrue(ex.getMessage().contains("លើសពីសមតុល្យនៅខ្វះ"));
            verify(paymentRepository, never()).save(any());
        }

        @Test
        @DisplayName("3.2 Partial payment decrements balance and keeps status PARTIAL")
        void shouldSupportPartialPayment() {
            Invoice invoice = new Invoice();
            invoice.setId(101L);
            invoice.setInvoiceNo("INV-2026-002");
            invoice.setTotalAmount(new BigDecimal("200.00"));
            invoice.setPaidAmount(BigDecimal.ZERO);
            invoice.setBalanceAmount(new BigDecimal("200.00"));
            invoice.setStatus("UNPAID");
            invoice.setBranchId(1L);
            invoice.setIsDeleted(0);

            when(invoiceRepository.findById(101L)).thenReturn(Optional.of(invoice));
            when(feeService.getCurrentExchangeRate()).thenReturn(new ExchangeRateDto(1L, LocalDate.now(), new BigDecimal("4100.00")));
            when(paymentRepository.getNextReceiptSeq()).thenReturn(1L);
            when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

            CreatePaymentRequest req = new CreatePaymentRequest();
            req.setInvoiceId(101L);
            req.setAmount(new BigDecimal("80.00")); // Partial pay $80 of $200
            req.setPaymentMethod("CASH");

            SysUser user = new SysUser();
            user.setUsername("cashier1");

            ReceiptDto receipt = paymentService.processPayment(req, user);

            assertNotNull(receipt);
            assertEquals(new BigDecimal("80.00"), invoice.getPaidAmount());
            assertEquals(new BigDecimal("120.00"), invoice.getBalanceAmount());
            assertEquals("PARTIAL", invoice.getStatus());
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }

        @Test
        @DisplayName("3.3 Full payment sets balance to 0 and status to PAID")
        void shouldCompleteFullPayment() {
            Invoice invoice = new Invoice();
            invoice.setId(102L);
            invoice.setInvoiceNo("INV-2026-003");
            invoice.setTotalAmount(new BigDecimal("150.00"));
            invoice.setPaidAmount(new BigDecimal("50.00"));
            invoice.setBalanceAmount(new BigDecimal("100.00"));
            invoice.setStatus("PARTIAL");
            invoice.setBranchId(1L);
            invoice.setIsDeleted(0);

            when(invoiceRepository.findById(102L)).thenReturn(Optional.of(invoice));
            when(feeService.getCurrentExchangeRate()).thenReturn(new ExchangeRateDto(1L, LocalDate.now(), new BigDecimal("4100.00")));
            when(paymentRepository.getNextReceiptSeq()).thenReturn(2L);
            when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

            CreatePaymentRequest req = new CreatePaymentRequest();
            req.setInvoiceId(102L);
            req.setAmount(new BigDecimal("100.00")); // Pay exactly remaining balance $100
            req.setPaymentMethod("BANK");

            SysUser user = new SysUser();
            user.setUsername("cashier1");

            ReceiptDto receipt = paymentService.processPayment(req, user);

            assertNotNull(receipt);
            assertEquals(new BigDecimal("150.00"), invoice.getPaidAmount());
            assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getBalanceAmount()));
            assertEquals("PAID", invoice.getStatus());
        }
    }

    // =========================================================================
    // RULE 4: Stock Transaction & Atomic Deduction
    // =========================================================================
    @Nested
    @DisplayName("Rule 4: Stock Transaction & Non-Negative Enforcement")
    class StockTransactionRuleTests {

        @Mock private PosSaleRepository posSaleRepository;
        @Mock private PosSaleLineRepository posSaleLineRepository;
        @Mock private ItemRepository itemRepository;
        @Mock private StockMovementRepository stockMovementRepository;
        @Mock private CashShiftRepository shiftRepository;
        @Mock private com.school.user.SysUserRepository userRepository;
        @Mock private StudentRepository studentRepository;
        @Mock private SchoolInfoRepository schoolInfoRepository;
        @Mock private AuditLogService auditLogService;

        @InjectMocks
        private PosService posService;

        @Test
        @DisplayName("4.1 Deducting more than available stock is rejected with BadRequestException")
        void shouldRejectWhenStockInsufficient() {
            SysUser cashier = new SysUser();
            cashier.setId(1L);
            cashier.setUsername("cashier1");
            when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));

            Item item = new Item();
            item.setId(50L);
            item.setNameKm("សៀវភៅសរសេរ A4");
            item.setStockQty(5); // Only 5 available in stock
            item.setPrice(new BigDecimal("1.50"));
            item.setIsDeleted(0);

            when(itemRepository.findById(50L)).thenReturn(Optional.of(item));
            when(posSaleRepository.getNextSaleSeq()).thenReturn(1L);

            CreatePosSaleRequest req = new CreatePosSaleRequest();
            req.setPaymentMethod("CASH");
            req.setPaid(new BigDecimal("15.00"));
            CreatePosSaleLineRequest line = new CreatePosSaleLineRequest();
            line.setItemId(50L);
            line.setQty(10); // Requesting 10
            req.setItems(List.of(line));

            BadRequestException ex = assertThrows(BadRequestException.class, () -> posService.createSale(req, 1L, 1L));
            assertTrue(ex.getMessage().contains("មិនគ្រប់គ្រាន់ទេ"));
            assertEquals(5, item.getStockQty()); // Stock remained unchanged
            verify(stockMovementRepository, never()).save(any());
        }

        @Test
        @DisplayName("4.2 Atomic deduction updates stock quantity and logs POS_SALE movement")
        void shouldDeductStockAndRecordMovement() {
            SysUser cashier = new SysUser();
            cashier.setId(1L);
            cashier.setUsername("cashier1");
            when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));

            Item item = new Item();
            item.setId(51L);
            item.setNameKm("ប៊ិចខៀវ");
            item.setStockQty(20);
            item.setPrice(new BigDecimal("0.50"));
            item.setUnit("ដើម");
            item.setIsDeleted(0);

            when(itemRepository.findById(51L)).thenReturn(Optional.of(item));
            when(posSaleRepository.getNextSaleSeq()).thenReturn(5L);
            when(posSaleRepository.save(any(PosSale.class))).thenAnswer(i -> {
                PosSale s = i.getArgument(0);
                s.setId(10L);
                return s;
            });

            CreatePosSaleRequest req = new CreatePosSaleRequest();
            req.setPaymentMethod("CASH");
            req.setPaid(new BigDecimal("5.00"));
            CreatePosSaleLineRequest line = new CreatePosSaleLineRequest();
            line.setItemId(51L);
            line.setQty(6); // Buy 6 pens
            req.setItems(List.of(line));

            PosSaleDto sale = posService.createSale(req, 1L, 1L);

            assertNotNull(sale);
            assertEquals(14, item.getStockQty()); // 20 - 6 = 14
            verify(itemRepository, times(1)).save(item);
            verify(stockMovementRepository, times(1)).save(argThat(sm ->
                    sm.getQty() == 6 && "POS_SALE".equals(sm.getMovementType())
            ));
        }
    }

    // =========================================================================
    // RULE 5: Promotion Decision
    // =========================================================================
    @Nested
    @DisplayName("Rule 5: Promotion Decision (PROMOTE vs RETAIN vs GRADUATE)")
    class PromotionDecisionRuleTests {

        @Mock private PromotionBatchRepository promotionBatchRepository;
        @Mock private PromotionItemRepository promotionItemRepository;
        @Mock private AcademicYearRepository academicYearRepository;
        @Mock private SchoolClassRepository schoolClassRepository;
        @Mock private EnrollmentRepository enrollmentRepository;
        @Mock private ResultSummaryRepository resultSummaryRepository;
        @Mock private GradeRepository gradeRepository;
        @Mock private AuditLogService auditLogService;
        @Mock private SchoolClassService schoolClassService;

        @InjectMocks
        private PromotionService promotionService;

        @Test
        @DisplayName("5.1 Promotes when yearly average >= pass mark and next grade exists")
        void shouldPromoteWhenScoreAbovePassMarkAndNextGradeExists() {
            AcademicYear fromYear = new AcademicYear(); fromYear.setId(1L); fromYear.setName("2024-2025");
            AcademicYear toYear = new AcademicYear(); toYear.setId(2L); toYear.setName("2025-2026");

            Grade g7 = new Grade(); g7.setId(7L); g7.setNameKm("ថ្នាក់ទី ៧"); g7.setNextGradeId(8L);
            Grade g8 = new Grade(); g8.setId(8L); g8.setNameKm("ថ្នាក់ទី ៨");

            SchoolClass c7 = new SchoolClass(); c7.setId(10L); c7.setName("ថ្នាក់ទី ៧ ក"); c7.setGrade(g7); c7.setAcademicYear(fromYear);
            SchoolClass c8 = new SchoolClass(); c8.setId(20L); c8.setName("ថ្នាក់ទី ៨ ក"); c8.setGrade(g8); c8.setAcademicYear(toYear);

            Student stu = new Student(); stu.setId(1L); stu.setCode("STU01"); stu.setNameKm("សុខ ពិសិដ្ឋ");
            Enrollment enroll = new Enrollment(); enroll.setId(100L); enroll.setStudent(stu); enroll.setSchoolClass(c7);

            ResultSummary summary = new ResultSummary();
            summary.setAverageScore(new BigDecimal("7.50")); // 7.50 >= 5.00 pass mark

            when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(fromYear));
            when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(toYear));
            when(schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(2L, 0)).thenReturn(List.of(c8));
            when(promotionBatchRepository.findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(1L, 2L, "DRAFT", 0))
                    .thenReturn(Optional.empty());
            when(enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                    .thenReturn(List.of(enroll));
            when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(100L, 0)).thenReturn(List.of(summary));
            when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(i -> {
                PromotionBatch b = i.getArgument(0);
                b.setId(1L);
                return b;
            });

            CreatePromotionBatchRequest req = new CreatePromotionBatchRequest();
            req.setFromYearId(1L);
            req.setToYearId(2L);
            req.setPassMark(new BigDecimal("5.00"));

            PromotionBatchDto batch = promotionService.createOrGetDraftBatch(req, "DIRECTOR");

            assertNotNull(batch);
            verify(promotionItemRepository, times(1)).saveAll(argThat(items -> {
                for (PromotionItem item : items) {
                    if ("PROMOTE".equals(item.getDecision()) && item.getTargetClass() != null && item.getTargetClass().getId().equals(20L)) {
                        return true;
                    }
                }
                return false;
            }));
        }

        @Test
        @DisplayName("5.2 Retains when yearly average < pass mark")
        void shouldRetainWhenScoreBelowPassMark() {
            AcademicYear fromYear = new AcademicYear(); fromYear.setId(1L); fromYear.setName("2024-2025");
            AcademicYear toYear = new AcademicYear(); toYear.setId(2L); toYear.setName("2025-2026");

            Grade g7 = new Grade(); g7.setId(7L); g7.setNameKm("ថ្នាក់ទី ៧"); g7.setNextGradeId(8L);
            SchoolClass c7From = new SchoolClass(); c7From.setId(10L); c7From.setName("ថ្នាក់ទី ៧ ក"); c7From.setGrade(g7); c7From.setAcademicYear(fromYear);
            SchoolClass c7To = new SchoolClass(); c7To.setId(15L); c7To.setName("ថ្នាក់ទី ៧ ក"); c7To.setGrade(g7); c7To.setAcademicYear(toYear);

            Student stu = new Student(); stu.setId(2L); stu.setCode("STU02"); stu.setNameKm("ចាន់ វិបុល");
            Enrollment enroll = new Enrollment(); enroll.setId(101L); enroll.setStudent(stu); enroll.setSchoolClass(c7From);

            ResultSummary summary = new ResultSummary();
            summary.setAverageScore(new BigDecimal("4.20")); // 4.20 < 5.00 pass mark -> RETAIN

            when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(fromYear));
            when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(toYear));
            when(schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(2L, 0)).thenReturn(List.of(c7To));
            when(promotionBatchRepository.findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(1L, 2L, "DRAFT", 0))
                    .thenReturn(Optional.empty());
            when(enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                    .thenReturn(List.of(enroll));
            when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(101L, 0)).thenReturn(List.of(summary));
            when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(i -> {
                PromotionBatch b = i.getArgument(0);
                b.setId(2L);
                return b;
            });

            CreatePromotionBatchRequest req = new CreatePromotionBatchRequest();
            req.setFromYearId(1L);
            req.setToYearId(2L);
            req.setPassMark(new BigDecimal("5.00"));

            PromotionBatchDto batch = promotionService.createOrGetDraftBatch(req, "DIRECTOR");

            assertNotNull(batch);
            verify(promotionItemRepository, times(1)).saveAll(argThat(items -> {
                for (PromotionItem item : items) {
                    if ("RETAIN".equals(item.getDecision())) {
                        return true;
                    }
                }
                return false;
            }));
        }

        @Test
        @DisplayName("5.3 Graduates when score >= pass mark but next grade is null (final grade)")
        void shouldGraduateWhenFinalGradeCompleted() {
            AcademicYear fromYear = new AcademicYear(); fromYear.setId(1L); fromYear.setName("2024-2025");
            AcademicYear toYear = new AcademicYear(); toYear.setId(2L); toYear.setName("2025-2026");

            // Final Grade (e.g. Grade 12 has no next grade)
            Grade g12 = new Grade(); g12.setId(12L); g12.setNameKm("ថ្នាក់ទី ១២"); g12.setNextGradeId(null);
            SchoolClass c12 = new SchoolClass(); c12.setId(120L); c12.setName("ថ្នាក់ទី ១២ ក"); c12.setGrade(g12); c12.setAcademicYear(fromYear);

            Student stu = new Student(); stu.setId(3L); stu.setCode("STU03"); stu.setNameKm("ហេង សីហា");
            Enrollment enroll = new Enrollment(); enroll.setId(102L); enroll.setStudent(stu); enroll.setSchoolClass(c12);

            ResultSummary summary = new ResultSummary();
            summary.setAverageScore(new BigDecimal("8.00")); // Passed grade 12

            when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(fromYear));
            when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(toYear));
            when(schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(2L, 0)).thenReturn(Collections.emptyList());
            when(promotionBatchRepository.findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(1L, 2L, "DRAFT", 0))
                    .thenReturn(Optional.empty());
            when(enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                    .thenReturn(List.of(enroll));
            when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(102L, 0)).thenReturn(List.of(summary));
            when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(i -> {
                PromotionBatch b = i.getArgument(0);
                b.setId(3L);
                return b;
            });

            CreatePromotionBatchRequest req = new CreatePromotionBatchRequest();
            req.setFromYearId(1L);
            req.setToYearId(2L);
            req.setPassMark(new BigDecimal("5.00"));

            PromotionBatchDto batch = promotionService.createOrGetDraftBatch(req, "DIRECTOR");

            assertNotNull(batch);
            verify(promotionItemRepository, times(1)).saveAll(argThat(items -> {
                for (PromotionItem item : items) {
                    if ("GRADUATE".equals(item.getDecision()) && item.getTargetClass() == null) {
                        return true;
                    }
                }
                return false;
            }));
        }
    }
}
