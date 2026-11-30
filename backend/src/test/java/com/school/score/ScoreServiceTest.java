package com.school.score;

import com.school.attendance.AttendanceRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacher;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectGradeRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.academicyear.Term;
import com.school.institution.academicyear.TermRepository;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.dto.ClassResultSheetDto;
import com.school.score.dto.SaveScoresRequest;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

    @Mock
    private ExamRepository examRepository;

    @Mock
    private GradingScaleRepository gradingScaleRepository;

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private ScoreLockRepository scoreLockRepository;

    @Mock
    private ResultSummaryRepository resultSummaryRepository;

    @Mock
    private HonorRollRepository honorRollRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private TermRepository termRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private ClassSubjectTeacherRepository classSubjectTeacherRepository;

    @Mock
    private SubjectGradeRepository subjectGradeRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ScoreService scoreService;

    private Exam mockExam;
    private SchoolClass mockClass;
    private Subject mockMathSubject;
    private Subject mockKhmerSubject;
    private Enrollment mockEnroll1;
    private Enrollment mockEnroll2;
    private Student mockStudent1;
    private Student mockStudent2;
    private List<GradingScale> mockGradingScales;

    @BeforeEach
    void setUp() {
        AcademicYear year = new AcademicYear();
        year.setName("២០២៦-២០២៧");

        Term term = new Term();
        term.setName("ឆមាសទី ១");

        mockExam = new Exam("ប្រឡងប្រចាំខែ វិច្ឆិកា ២០២៦", "MONTHLY", year, term, 11);

        mockClass = new SchoolClass();
        mockClass.setName("ថ្នាក់ទី ៧ក");

        mockMathSubject = new Subject("MATH", "គណិតវិទ្យា", "Mathematics", BigDecimal.valueOf(3.0), BigDecimal.valueOf(100.0));
        mockMathSubject.setId(1L);
        mockKhmerSubject = new Subject("KHM", "ភាសាខ្មែរ", "Khmer", BigDecimal.valueOf(3.0), BigDecimal.valueOf(100.0));
        mockKhmerSubject.setId(2L);

        mockStudent1 = new Student();
        mockStudent1.setId(1L);
        mockStudent1.setCode("STU-001");
        mockStudent1.setNameKm("ចាន់ វាសនា");

        mockStudent2 = new Student();
        mockStudent2.setId(2L);
        mockStudent2.setCode("STU-002");
        mockStudent2.setNameKm("កែវ សោភា");

        mockEnroll1 = new Enrollment();
        mockEnroll1.setId(1L);
        mockEnroll1.setStudent(mockStudent1);
        mockEnroll1.setSchoolClass(mockClass);

        mockEnroll2 = new Enrollment();
        mockEnroll2.setId(2L);
        mockEnroll2.setStudent(mockStudent2);
        mockEnroll2.setSchoolClass(mockClass);

        GradingScale scaleA = new GradingScale(BigDecimal.valueOf(90), BigDecimal.valueOf(100), "A", "ល្អប្រសើរ", BigDecimal.valueOf(4.0), 1);
        GradingScale scaleB = new GradingScale(BigDecimal.valueOf(80), BigDecimal.valueOf(89.99), "B", "ល្អណាស់", BigDecimal.valueOf(3.5), 2);
        GradingScale scaleF = new GradingScale(BigDecimal.valueOf(0), BigDecimal.valueOf(49.99), "F", "ធ្លាក់", BigDecimal.ZERO, 6);
        mockGradingScales = Arrays.asList(scaleA, scaleB, scaleF);
    }

    @Test
    @DisplayName("Checklist Rule 1: បញ្ចូលពិន្ទុលើសអតិបរមា -> ត្រូវបដិសេធ (Score > max_score must throw BadRequestException)")
    void testSaveScores_ExceedsMaxScore_ThrowsBadRequestException() {
        when(scoreLockRepository.existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(1L, 1L, 1, 0))
                .thenReturn(false);
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockExam));
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockClass));
        when(subjectRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockMathSubject));

        SaveScoresRequest req = new SaveScoresRequest();
        req.setExamId(1L);
        req.setClassId(1L);
        req.setSubjectId(1L);

        SaveScoresRequest.ScoreInputItem item = new SaveScoresRequest.ScoreInputItem();
        item.setEnrollmentId(1L);
        item.setScoreValue(BigDecimal.valueOf(105.0)); // លើសពី 100.00!
        req.setItems(Collections.singletonList(item));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                scoreService.saveScores(req, "teacher.vanna")
        );

        assertTrue(ex.getMessage().contains("ពិន្ទុមិនត្រឹមត្រូវ"));
        assertTrue(ex.getMessage().contains("100.0"));
        verify(scoreRepository, never()).save(any());
    }

    @Test
    @DisplayName("Checklist Rule 3a: ពិន្ទុត្រូវបាន Lock ហើយកែមិនបាន (Locked scores cannot be edited)")
    void testSaveScores_WhenLocked_ThrowsBadRequestException() {
        when(scoreLockRepository.existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(1L, 1L, 1, 0))
                .thenReturn(true);

        SaveScoresRequest req = new SaveScoresRequest();
        req.setExamId(1L);
        req.setClassId(1L);
        req.setSubjectId(1L);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                scoreService.saveScores(req, "teacher.vanna")
        );

        assertTrue(ex.getMessage().contains("ត្រូវបានចាក់សោរួចហើយ"));
        verify(scoreRepository, never()).save(any());
    }

    @Test
    @DisplayName("Checklist Rule 2: សរុប/មធ្យមភាគ/ចំណាត់ថ្នាក់ត្រូវ (ពិន្ទុស្មើ = ចំណាត់ថ្នាក់ដូចគ្នា)")
    void testComputeResults_EqualTotalsGetSameRank() {
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockExam));
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockClass));

        ClassSubjectTeacher cst1 = new ClassSubjectTeacher();
        cst1.setSubject(mockMathSubject);
        cst1.setSchoolClass(mockClass);

        ClassSubjectTeacher cst2 = new ClassSubjectTeacher();
        cst2.setSubject(mockKhmerSubject);
        cst2.setSchoolClass(mockClass);

        when(classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(1L, 0))
                .thenReturn(Arrays.asList(cst1, cst2));

        when(enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                .thenReturn(Arrays.asList(mockEnroll1, mockEnroll2));

        // Mock scores:
        // Student 1: Math 90, Khmer 95 -> Total: (90*3) + (95*3) = 270 + 285 = 555
        // Student 2: Math 95, Khmer 90 -> Total: (95*3) + (90*3) = 285 + 270 = 555
        // Both students have total = 555, average = 555 / 6 = 92.50
        Score s1_math = new Score(mockExam, mockEnroll1, mockMathSubject, BigDecimal.valueOf(90));
        Score s1_khm = new Score(mockExam, mockEnroll1, mockKhmerSubject, BigDecimal.valueOf(95));
        Score s2_math = new Score(mockExam, mockEnroll2, mockMathSubject, BigDecimal.valueOf(95));
        Score s2_khm = new Score(mockExam, mockEnroll2, mockKhmerSubject, BigDecimal.valueOf(90));

        when(scoreRepository.findByExamIdAndClassId(1L, 1L))
                .thenReturn(Arrays.asList(s1_math, s1_khm, s2_math, s2_khm));

        when(gradingScaleRepository.findByIsDeletedOrderBySortOrderAsc(0)).thenReturn(mockGradingScales);
        when(resultSummaryRepository.findByExamIdAndEnrollmentIdAndIsDeleted(eq(1L), anyLong(), eq(0)))
                .thenReturn(Optional.empty());
        when(honorRollRepository.findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(1L, 1L, 0))
                .thenReturn(Collections.emptyList());

        List<ResultSummary> savedSummaries = new ArrayList<>();
        when(resultSummaryRepository.save(any(ResultSummary.class))).thenAnswer(invocation -> {
            ResultSummary rs = invocation.getArgument(0);
            savedSummaries.add(rs);
            return rs;
        });
        when(resultSummaryRepository.findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(1L, 1L, 0))
                .thenReturn(savedSummaries);

        // When
        ClassResultSheetDto result = scoreService.computeResults(1L, 1L, "director");

        // Then: verify ResultSummary was saved
        verify(resultSummaryRepository, times(2)).save(any(ResultSummary.class));
        verify(honorRollRepository, times(2)).save(any(HonorRoll.class));

        // Check rankings from returned rows
        List<ClassResultSheetDto.StudentResultRowDto> rows = result.getRows();
        assertEquals(2, rows.size());

        ClassResultSheetDto.StudentResultRowDto row1 = rows.get(0);
        ClassResultSheetDto.StudentResultRowDto row2 = rows.get(1);

        // Both rows must have equal total score of 555.00
        assertEquals(new BigDecimal("555.00"), row1.getTotalScore());
        assertEquals(new BigDecimal("555.00"), row2.getTotalScore());

        // BOTH rows must have the SAME rank: 1!
        assertEquals(1, row1.getRankPosition(), "សិស្សទីមួយត្រូវតែទទួលបានចំណាត់ថ្នាក់លេខ ១");
        assertEquals(1, row2.getRankPosition(), "សិស្សទីពីរស្មើពិន្ទុត្រូវតែទទួលបានចំណាត់ថ្នាក់លេខ ១ ដូចគ្នា (ពិន្ទុស្មើ = ចំណាត់ថ្នាក់ដូចគ្នា)");

        assertEquals("A", row1.getGradeLetter());
        assertEquals("A", row2.getGradeLetter());
    }

    @Test
    @DisplayName("Lock Scores: នាយកសាលា ឬរដ្ឋបាលសិក្សាចាក់សោពិន្ទុជោគជ័យ")
    void testLockScores_Director_Success() {
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockExam));
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockClass));
        when(scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(1L, 1L, 0))
                .thenReturn(Optional.empty());
        when(scoreLockRepository.save(any(ScoreLock.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() ->
                scoreService.lockScores(1L, 1L, "director", true)
        );

        verify(scoreLockRepository).save(any(ScoreLock.class));
        verify(auditLogService).record(eq("LOCK_SCORES"), eq("SCORE_LOCK"), any(), any(), any(), any(), eq("director"), any(), any());
    }

    @Test
    @DisplayName("Lock Scores: អ្នកគ្មានសិទ្ធិ (គ្មាន Privilege) ត្រូវបដិសេធ")
    void testLockScores_Unauthorized_ThrowsBadRequestException() {
        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                scoreService.lockScores(1L, 1L, "teacher.vanna", false)
        );
        assertTrue(ex.getMessage().contains("មានតែនាយកសាលា ឬរដ្ឋបាលសិក្សា"));
        verify(scoreLockRepository, never()).save(any());
    }

    @Test
    @DisplayName("Unlock Scores: ដោះសោពិន្ទុត្រូវកត់ត្រា Audit Entry ជាមួយមូលហេតុ")
    void testUnlockScores_WritesAuditLogWithReason() {
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockExam));
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockClass));

        ScoreLock lock = new ScoreLock(mockExam, mockClass, "director");
        lock.setIsLocked(1);
        when(scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(1L, 1L, 0))
                .thenReturn(Optional.of(lock));

        scoreService.unlockScores(1L, 1L, "កែតម្រូវពិន្ទុភាសាខ្មែរតាមសំណើលោកគ្រូ", "director", true);

        assertEquals(0, lock.getIsLocked());
        assertEquals("director", lock.getUnlockedBy());
        assertEquals("កែតម្រូវពិន្ទុភាសាខ្មែរតាមសំណើលោកគ្រូ", lock.getUnlockReason());

        verify(auditLogService).record(
                eq("UNLOCK_SCORES"),
                eq("SCORE_LOCK"),
                any(),
                contains("កែតម្រូវពិន្ទុភាសាខ្មែរតាមសំណើលោកគ្រូ"),
                eq("LOCKED"),
                contains("UNLOCKED"),
                eq("director"),
                any(),
                any()
        );
    }
}
