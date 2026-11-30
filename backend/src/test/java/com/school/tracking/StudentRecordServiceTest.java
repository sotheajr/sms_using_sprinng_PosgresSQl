package com.school.tracking;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.audit.AuditLogService;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Guardian;
import com.school.student.GuardianRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.tracking.dto.CreateRecordEntryRequest;
import com.school.tracking.dto.CumulativeRecordBookDto;
import com.school.tracking.dto.StudentRecordEntryDto;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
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
class StudentRecordServiceTest {

    @Mock
    private StudentRecordEntryRepository studentRecordEntryRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private GuardianRepository guardianRepository;

    @Mock
    private ResultSummaryRepository resultSummaryRepository;

    @Mock
    private CertificateIssueRepository certificateIssueRepository;

    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private StudentRecordService studentRecordService;

    private Student student;
    private SchoolClass schoolClass;
    private AcademicYear academicYear;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("ស៊ុន វិសាល");
        student.setNameEn("SUN VISAL");
        student.setGender("MALE");
        student.setDob(LocalDate.of(2013, 5, 12));
        student.setPob("ភ្នំពេញ");
        student.setStatus("ACTIVE");

        academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");

        schoolClass = new SchoolClass();
        schoolClass.setId(1L);
        schoolClass.setName("ថ្នាក់ទី ៧ក");

        enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);
        enrollment.setAcademicYear(academicYear);
        enrollment.setSchoolClass(schoolClass);
        enrollment.setStatus("ACTIVE");
        enrollment.setEnrolledDate(LocalDate.of(2026, 10, 1));
    }

    @Test
    @DisplayName("សៀវភៅសិក្ខាគារិកចងក្រងប្រវត្តិការចុះឈ្មោះ លទ្ធផលសិក្សាប្រចាំឆ្នាំ និងកំណត់ត្រាកិរិយាមារយាទ")
    void testGetCumulativeRecordBook_CombinesAllHistory() {
        // Arrange
        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student));

        SchoolInfo info = new SchoolInfo();
        info.setNameKm("សាលារៀន ជំនាន់ថ្មី");
        info.setDirectorName("ឯកឧត្តម បណ្ឌិត នាយកសាលា");
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.of(info));

        Guardian g = new Guardian();
        g.setId(1L);
        g.setName("ស៊ុន សុខា");
        g.setRelation("ឪពុក");
        g.setPhone("012 345 678");
        g.setIsPrimary(1);
        when(guardianRepository.findAllByStudentIdAndIsDeleted(1L, 0)).thenReturn(List.of(g));

        when(enrollmentRepository.findAllByStudentIdAndIsDeletedOrderByEnrolledDateDesc(1L, 0))
                .thenReturn(List.of(enrollment));

        ResultSummary rs = new ResultSummary();
        rs.setTotalScore(new BigDecimal("285.00"));
        rs.setAverageScore(new BigDecimal("95.00"));
        rs.setRankPosition(1);
        rs.setGradeLetter("A");
        rs.setPassed(1);
        when(resultSummaryRepository.findByEnrollmentIdAndIsDeleted(1L, 0)).thenReturn(List.of(rs));

        StudentRecordEntry entry = new StudentRecordEntry(student, "CONDUCT", LocalDate.of(2026, 10, 15), "គោរពវិន័យបានល្អ", null);
        when(studentRecordEntryRepository.findByStudentIdAndIsDeletedOrderByEntryDateDesc(1L, 0))
                .thenReturn(List.of(entry));

        when(certificateIssueRepository.findByStudentIdAndIsDeletedOrderByIssuedDateDesc(1L, 0))
                .thenReturn(List.of());

        // Act
        CumulativeRecordBookDto book = studentRecordService.getCumulativeRecordBook(1L);

        // Assert
        assertNotNull(book);
        assertEquals("ស៊ុន វិសាល", book.getNameKm());
        assertEquals("STU-2026-0001", book.getStudentCode());
        assertEquals("សាលារៀន ជំនាន់ថ្មី", book.getSchoolNameKm());
        assertEquals(1, book.getGuardians().size());
        assertEquals("ស៊ុន សុខា", book.getGuardians().get(0).getName());

        // ផ្ទៀងផ្ទាត់ប្រវត្តិចុះឈ្មោះ និងលទ្ធផលប្រចាំឆ្នាំ
        assertEquals(1, book.getEnrollmentHistory().size());
        assertEquals("ថ្នាក់ទី ៧ក", book.getEnrollmentHistory().get(0).getClassName());
        assertEquals(new BigDecimal("285.00"), book.getEnrollmentHistory().get(0).getYearlyTotal());
        assertEquals(new BigDecimal("95.00"), book.getEnrollmentHistory().get(0).getYearlyAverage());
        assertEquals(1, book.getEnrollmentHistory().get(0).getYearlyRank());
        assertEquals("A", book.getEnrollmentHistory().get(0).getYearlyGradeLetter());
        assertTrue(book.getEnrollmentHistory().get(0).getPassed());

        // ផ្ទៀងផ្ទាត់កំណត់ត្រាកិរិយាមារយាទ
        assertEquals(1, book.getRecordEntries().size());
        assertEquals("CONDUCT", book.getRecordEntries().get(0).getEntryType());
        assertEquals("កិរិយាមារយាទ", book.getRecordEntries().get(0).getEntryTypeLabel());
        assertEquals("គោរពវិន័យបានល្អ", book.getRecordEntries().get(0).getDescription());
    }

    @Test
    @DisplayName("បន្ថែមកំណត់ត្រាសិស្សជោគជ័យ និងកត់ត្រាក្នុង Audit Log")
    void testAddRecordEntry_Success() {
        // Arrange
        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student));

        SysUser user = new SysUser();
        user.setUsername("teacher.vanna");
        user.setFullNameKh("ហេង វណ្ណា");
        when(sysUserRepository.findByUsernameAndIsDeleted("teacher.vanna", 0)).thenReturn(Optional.of(user));

        when(studentRecordEntryRepository.save(any(StudentRecordEntry.class))).thenAnswer(invocation -> {
            StudentRecordEntry e = invocation.getArgument(0);
            e.setId(10L);
            return e;
        });

        CreateRecordEntryRequest req = new CreateRecordEntryRequest();
        req.setStudentId(1L);
        req.setEntryType("AWARD");
        req.setEntryDate(LocalDate.of(2026, 11, 20));
        req.setDescription("ទទួលបានមេដាយមាសក្នុងការប្រកួតគណិតវិទ្យា");

        // Act
        StudentRecordEntryDto result = studentRecordService.addRecordEntry(req, "teacher.vanna");

        // Assert
        assertNotNull(result);
        assertEquals("AWARD", result.getEntryType());
        assertEquals("ការលើកសរសើរ / រង្វាន់", result.getEntryTypeLabel());
        assertEquals("ទទួលបានមេដាយមាសក្នុងការប្រកួតគណិតវិទ្យា", result.getDescription());
        assertEquals("ហេង វណ្ណា", result.getRecordedByName());

        verify(studentRecordEntryRepository, times(1)).save(any(StudentRecordEntry.class));
        verify(auditLogService, times(1)).record(eq("ADD_STUDENT_RECORD_ENTRY"), eq("STUDENT_RECORD_ENTRY"), anyString(), anyString(), isNull(), anyString(), eq("teacher.vanna"), isNull(), eq(1L));
    }
}
