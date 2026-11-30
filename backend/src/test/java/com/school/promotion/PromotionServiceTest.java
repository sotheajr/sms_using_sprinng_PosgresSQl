package com.school.promotion;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.schoolclass.SchoolClassService;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionBatchRepository promotionBatchRepository;
    @Mock
    private PromotionItemRepository promotionItemRepository;
    @Mock
    private AcademicYearRepository academicYearRepository;
    @Mock
    private SchoolClassRepository schoolClassRepository;
    @Mock
    private SchoolClassService schoolClassService;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private ResultSummaryRepository resultSummaryRepository;
    @Mock
    private GradeRepository gradeRepository;

    @InjectMocks
    private PromotionService promotionService;

    private AcademicYear fromYear;
    private AcademicYear toYear;
    private Grade grade11;
    private Grade grade12;
    private SchoolClass class11A;
    private SchoolClass class12A;
    private Student studentPass;
    private Student studentFail;
    private Enrollment enrollPass;
    private Enrollment enrollFail;

    @BeforeEach
    void setUp() {
        fromYear = new AcademicYear();
        fromYear.setId(1L);
        fromYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");

        toYear = new AcademicYear();
        toYear.setId(2L);
        toYear.setName("ឆ្នាំសិក្សា ២០២៧-២០២៨");

        grade11 = new Grade();
        grade11.setId(11L);
        grade11.setNameKm("ថ្នាក់ទី១១");
        grade11.setNextGradeId(12L);

        grade12 = new Grade();
        grade12.setId(12L);
        grade12.setNameKm("ថ្នាក់ទី១២");
        grade12.setNextGradeId(null); // Last grade!

        class11A = new SchoolClass();
        class11A.setId(101L);
        class11A.setName("ថ្នាក់ទី១១A");
        class11A.setGrade(grade11);
        class11A.setAcademicYear(fromYear);

        class12A = new SchoolClass();
        class12A.setId(201L);
        class12A.setName("ថ្នាក់ទី១២A");
        class12A.setGrade(grade12);
        class12A.setAcademicYear(toYear);

        studentPass = new Student();
        studentPass.setId(1L);
        studentPass.setCode("STU-2026-0001");
        studentPass.setNameKm("សិស្ស ពូកែ");

        studentFail = new Student();
        studentFail.setId(2L);
        studentFail.setCode("STU-2026-0002");
        studentFail.setNameKm("សិស្ស ខ្សោយ");

        enrollPass = new Enrollment();
        enrollPass.setId(11L);
        enrollPass.setStudent(studentPass);
        enrollPass.setSchoolClass(class11A);
        enrollPass.setAcademicYear(fromYear);
        enrollPass.setStatus("ACTIVE");

        enrollFail = new Enrollment();
        enrollFail.setId(12L);
        enrollFail.setStudent(studentFail);
        enrollFail.setSchoolClass(class11A);
        enrollFail.setAcademicYear(fromYear);
        enrollFail.setStatus("ACTIVE");
    }

    @Test
    void testCreateDraftBatch_AutoEvaluatesPromotionAndRetain() {
        CreatePromotionBatchRequest req = new CreatePromotionBatchRequest();
        req.setFromYearId(1L);
        req.setToYearId(2L);
        req.setPassMark(new BigDecimal("5.00"));

        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(fromYear));
        when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(toYear));
        when(schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(2L, 0)).thenReturn(List.of(class12A));
        when(enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                .thenReturn(List.of(enrollPass, enrollFail));

        // studentPass has average 7.50
        ResultSummary rsPass = new ResultSummary();
        rsPass.setAverageScore(new BigDecimal("7.50"));
        when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(11L, 0)).thenReturn(List.of(rsPass));

        // studentFail has average 3.50
        ResultSummary rsFail = new ResultSummary();
        rsFail.setAverageScore(new BigDecimal("3.50"));
        when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(12L, 0)).thenReturn(List.of(rsFail));

        when(promotionBatchRepository.findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(1L, 2L, "DRAFT", 0))
                .thenReturn(Optional.empty());

        when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(invocation -> {
            PromotionBatch b = invocation.getArgument(0);
            b.setId(50L);
            return b;
        });
        when(schoolClassRepository.save(any(SchoolClass.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PromotionBatchDto batch = promotionService.createOrGetDraftBatch(req, "developer");
        assertNotNull(batch);
        assertEquals("DRAFT", batch.getStatus());
        assertEquals(2, batch.getItems().size());

        // studentPass is PROMOTED to class12A
        PromotionItemDto itemPass = batch.getItems().stream()
                .filter(i -> i.getStudentId().equals(1L)).findFirst().orElseThrow();
        assertEquals("PROMOTE", itemPass.getDecision());
        assertEquals(201L, itemPass.getTargetClassId());

        // studentFail is RETAINED
        PromotionItemDto itemFail = batch.getItems().stream()
                .filter(i -> i.getStudentId().equals(2L)).findFirst().orElseThrow();
        assertEquals("RETAIN", itemFail.getDecision());
    }

    @Test
    void testApproveBatch_CreatesNewEnrollmentsInNewYear() {
        PromotionBatch batch = new PromotionBatch();
        batch.setId(50L);
        batch.setFromYear(fromYear);
        batch.setToYear(toYear);
        batch.setStatus("DRAFT");
        batch.setBranchId(1L);

        PromotionItem itemPass = new PromotionItem();
        itemPass.setId(501L);
        itemPass.setBatch(batch);
        itemPass.setEnrollment(enrollPass);
        itemPass.setStudent(studentPass);
        itemPass.setFromClass(class11A);
        itemPass.setTargetClass(class12A);
        itemPass.setDecision("PROMOTE");

        when(promotionBatchRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(batch));
        when(promotionItemRepository.findAllByBatchIdAndIsDeletedOrderByIdAsc(50L, 0)).thenReturn(List.of(itemPass));
        when(enrollmentRepository.existsByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(1L, 2L, "ACTIVE", 0))
                .thenReturn(false);

        when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(inv -> inv.getArgument(0));

        PromotionBatchDto approved = promotionService.approveBatch(50L, "director");
        assertEquals("APPROVED", approved.getStatus());
        assertEquals("director", approved.getApprovedBy());

        // Verify new enrollment created in toYear (2L)
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void testCancelBatch_DoesNotCreateEnrollments() {
        PromotionBatch batch = new PromotionBatch();
        batch.setId(50L);
        batch.setStatus("DRAFT");

        when(promotionBatchRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(batch));
        when(promotionBatchRepository.save(any(PromotionBatch.class))).thenAnswer(inv -> inv.getArgument(0));

        PromotionBatchDto cancelled = promotionService.cancelBatch(50L, "developer");
        assertEquals("CANCELLED", cancelled.getStatus());
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }
}
