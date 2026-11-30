package com.school.tracking;

import com.school.attendance.Attendance;
import com.school.attendance.AttendanceRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.Subject;
import com.school.common.audit.AuditLogService;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.score.Score;
import com.school.score.ScoreRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.tracking.dto.SaveStudyTrackingRequest;
import com.school.tracking.dto.StudyTrackingDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudyTrackingServiceTest {

    @Mock
    private StudyTrackingRepository studyTrackingRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private ExamRepository examRepository;

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private ResultSummaryRepository resultSummaryRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private StudyTrackingService studyTrackingService;

    private Enrollment enrollment;
    private Student student;
    private SchoolClass schoolClass;
    private AcademicYear academicYear;
    private Exam exam;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("ស៊ុន វិសាល");
        student.setNameEn("SUN VISAL");
        student.setGender("M");

        academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");
        academicYear.setStartDate(LocalDate.of(2026, 10, 1));
        academicYear.setEndDate(LocalDate.of(2027, 7, 31));

        schoolClass = new SchoolClass();
        schoolClass.setId(1L);
        schoolClass.setName("ថ្នាក់ទី ៧ក");

        enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);
        enrollment.setAcademicYear(academicYear);
        enrollment.setSchoolClass(schoolClass);
        enrollment.setStatus("ACTIVE");

        exam = new Exam();
        exam.setId(1L);
        exam.setName("ប្រឡងប្រចាំខែវិច្ឆិកា ២០២៦");
        exam.setExamMonth(11);
        exam.setAcademicYear(academicYear);
    }

    @Test
    @DisplayName("សៀវភៅតាមដានទាញវត្តមាន និងពិន្ទុ/ចំណាត់ថ្នាក់ដោយស្វ័យប្រវត្តិ មិនបាច់វាយម្តងទៀត")
    void testGetStudentTracking_PullsAttendanceAndScoresAutomatically() {
        // Arrange
        when(enrollmentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(enrollment));

        SchoolInfo info = new SchoolInfo();
        info.setNameKm("សាលារៀន ជំនាន់ថ្មី");
        info.setDirectorName("ឯកឧត្តម បណ្ឌិត នាយកសាលា");
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.of(info));

        // Mock Step 7 Attendance data: 3 present, 1 permission
        Attendance a1 = new Attendance(); a1.setStatus("PRESENT");
        Attendance a2 = new Attendance(); a2.setStatus("PRESENT");
        Attendance a3 = new Attendance(); a3.setStatus("PRESENT");
        Attendance a4 = new Attendance(); a4.setStatus("PERMISSION");
        when(attendanceRepository.findAllByEnrollmentIdAndDateRange(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(a1, a2, a3, a4));

        // Mock Step 8 Scores/Rank data
        when(examRepository.findFirstByAcademicYearIdAndExamMonthAndIsDeleted(eq(1L), eq(11), eq(0)))
                .thenReturn(Optional.of(exam));

        ResultSummary summary = new ResultSummary();
        summary.setTotalScore(new BigDecimal("285.00"));
        summary.setAverageScore(new BigDecimal("95.00"));
        summary.setRankPosition(1);
        summary.setGradeLetter("A");
        summary.setPassed(1);
        when(resultSummaryRepository.findByExamIdAndEnrollmentIdAndIsDeleted(1L, 1L, 0))
                .thenReturn(Optional.of(summary));

        Subject sub1 = new Subject("KHM", "ភាសាខ្មែរ", "Khmer", new BigDecimal("3.0"), new BigDecimal("100.0"));
        Score s1 = new Score(exam, enrollment, sub1, new BigDecimal("95.00"));
        when(scoreRepository.findByExamIdAndEnrollmentIdAndIsDeleted(1L, 1L, 0))
                .thenReturn(List.of(s1));

        StudyTracking existingTracking = new StudyTracking(enrollment, "2026-11", "សិស្សរៀនពូកែ");
        existingTracking.setGuardianSigned(1);
        existingTracking.setSignedDate(LocalDate.of(2026, 11, 21));
        when(studyTrackingRepository.findByEnrollmentIdAndTrackingMonthAndIsDeleted(1L, "2026-11", 0))
                .thenReturn(Optional.of(existingTracking));

        // Act
        StudyTrackingDto result = studyTrackingService.getStudentTracking(1L, "2026-11");

        // Assert
        assertNotNull(result);
        assertEquals("STU-2026-0001", result.getStudentCode());
        assertEquals("ស៊ុន វិសាល", result.getStudentNameKm());
        assertEquals("ថ្នាក់ទី ៧ក", result.getClassName());

        // ផ្ទៀងផ្ទាត់ស្ថិតិវត្តមានទាញយកស្វ័យប្រវត្តិ
        assertEquals(3, result.getDaysPresent());
        assertEquals(0, result.getDaysAbsent());
        assertEquals(1, result.getDaysPermission());
        assertEquals(4, result.getTotalSchoolDays());
        assertEquals(75.0, result.getAttendancePercentage());

        // ផ្ទៀងផ្ទាត់ពិន្ទុ និងចំណាត់ថ្នាក់ទាញយកស្វ័យប្រវត្តិ
        assertEquals(new BigDecimal("285.00"), result.getTotalScore());
        assertEquals(new BigDecimal("95.00"), result.getAverageScore());
        assertEquals(1, result.getRankPosition());
        assertEquals("A", result.getGradeLetter());
        assertTrue(result.getPassed());
        assertEquals(1, result.getSubjectScores().size());
        assertEquals("KHM", result.getSubjectScores().get(0).getSubjectCode());

        // ផ្ទៀងផ្ទាត់មតិគ្រូ និងហត្ថលេខាអាណាព្យាបាល
        assertEquals("សិស្សរៀនពូកែ", result.getTeacherRemark());
        assertEquals(1, result.getGuardianSigned());
        assertEquals(LocalDate.of(2026, 11, 21), result.getSignedDate());
    }

    @Test
    @DisplayName("រក្សាទុកមតិយោបល់គ្រូ និងហត្ថលេខាអាណាព្យាបាលជោគជ័យ")
    void testSaveStudyTracking_Success() {
        // Arrange
        when(enrollmentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(enrollment));
        when(studyTrackingRepository.findByEnrollmentIdAndTrackingMonthAndIsDeleted(1L, "2026-11", 0))
                .thenReturn(Optional.empty());

        when(studyTrackingRepository.save(any(StudyTracking.class))).thenAnswer(invocation -> {
            StudyTracking t = invocation.getArgument(0);
            t.setId(10L);
            return t;
        });

        SaveStudyTrackingRequest req = new SaveStudyTrackingRequest();
        req.setEnrollmentId(1L);
        req.setTrackingMonth("2026-11");
        req.setTeacherRemark("សិស្សខិតខំប្រឹងប្រែងរៀនសូត្រ");
        req.setGuardianSigned(1);

        // Act
        StudyTrackingDto saved = studyTrackingService.saveStudyTracking(req, "teacher.vanna");

        // Assert
        verify(studyTrackingRepository, times(1)).save(any(StudyTracking.class));
        verify(auditLogService, times(1)).record(eq("SAVE_STUDY_TRACKING"), eq("STUDY_TRACKING"), anyString(), anyString(), isNull(), anyString(), eq("teacher.vanna"), isNull(), eq(1L));
    }
}
