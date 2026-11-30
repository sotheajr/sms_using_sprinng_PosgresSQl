package com.school.tracking;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.audit.AuditLogService;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import com.school.score.HonorRoll;
import com.school.score.HonorRollRepository;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.tracking.dto.BatchIssueCertificateRequest;
import com.school.tracking.dto.CertificateIssueDto;
import com.school.tracking.dto.CertificatePreviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateTemplateRepository certificateTemplateRepository;

    @Mock
    private CertificateIssueRepository certificateIssueRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private ExamRepository examRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private HonorRollRepository honorRollRepository;

    @Mock
    private ResultSummaryRepository resultSummaryRepository;

    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private CertificateService certificateService;

    private CertificateTemplate template;
    private Student student1;
    private Student student2;
    private SchoolClass schoolClass;
    private AcademicYear academicYear;
    private Exam exam;
    private Enrollment enrollment1;
    private Enrollment enrollment2;

    @BeforeEach
    void setUp() {
        template = new CertificateTemplate("ប័ណ្ណសរសើរសិស្សឆ្នើម", "ប័ណ្ណសរសើរ",
                "គណៈគ្រប់គ្រងសាលា សូមសម្តែងនូវការកោតសរសើរចំពោះ សិស្ស {student_name} នៃ {class_name} ដែលបានខិតខំប្រឹងប្រែងសិក្សា និងទទួលបានជ័យលាភី {reason} ក្នុងឆ្នាំសិក្សា {academic_year}។");
        template.setId(1L);

        student1 = new Student();
        student1.setId(1L);
        student1.setCode("STU-2026-0001");
        student1.setNameKm("ស៊ុន វិសាល");
        student1.setNameEn("SUN VISAL");

        student2 = new Student();
        student2.setId(4L);
        student2.setCode("STU-2026-0004");
        student2.setNameKm("ចាន់ ធីតា");
        student2.setNameEn("CHAN THIDA");

        academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");
        academicYear.setStartDate(LocalDate.of(2026, 10, 1));
        academicYear.setEndDate(LocalDate.of(2027, 7, 31));

        schoolClass = new SchoolClass();
        schoolClass.setId(1L);
        schoolClass.setName("ថ្នាក់ទី ៧ក");

        enrollment1 = new Enrollment();
        enrollment1.setId(1L);
        enrollment1.setStudent(student1);
        enrollment1.setSchoolClass(schoolClass);
        enrollment1.setAcademicYear(academicYear);

        enrollment2 = new Enrollment();
        enrollment2.setId(4L);
        enrollment2.setStudent(student2);
        enrollment2.setSchoolClass(schoolClass);
        enrollment2.setAcademicYear(academicYear);

        exam = new Exam();
        exam.setId(1L);
        exam.setName("ប្រឡងប្រចាំខែវិច្ឆិកា ២០២៦");
        exam.setAcademicYear(academicYear);
    }

    @Test
    @DisplayName("ចេញប័ណ្ណសរសើរជាក្រុមដល់សិស្សក្នុងតារាងកិត្តិយស ហើយលេខស៊េរីរត់ស្វ័យប្រវត្ត")
    void testBatchIssueCertificates_AutoSerialNumbersGenerated() {
        // Arrange
        when(certificateTemplateRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(template));
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(exam));
        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student1));
        when(studentRepository.findByIdAndIsDeleted(4L, 0)).thenReturn(Optional.of(student2));

        // Mock Honor Roll ranking: both Rank 1
        HonorRoll h1 = new HonorRoll();
        h1.setEnrollment(enrollment1);
        h1.setRankPosition(1);

        HonorRoll h2 = new HonorRoll();
        h2.setEnrollment(enrollment2);
        h2.setRankPosition(1);

        when(honorRollRepository.findByExamIdAndIsDeletedOrderByRankPositionAsc(1L, 0))
                .thenReturn(List.of(h1, h2));

        // Mock auto serial numbers using sequence
        when(certificateIssueRepository.getNextSerialVal()).thenReturn(1L, 2L);

        when(certificateIssueRepository.save(any(CertificateIssue.class))).thenAnswer(invocation -> {
            CertificateIssue issue = invocation.getArgument(0);
            return issue;
        });

        when(enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(eq(1L), eq("ACTIVE"), eq(0)))
                .thenReturn(Optional.of(enrollment1));
        when(enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(eq(4L), eq("ACTIVE"), eq(0)))
                .thenReturn(Optional.of(enrollment2));

        BatchIssueCertificateRequest req = new BatchIssueCertificateRequest();
        req.setTemplateId(1L);
        req.setExamId(1L);
        req.setReason("ទទួលបានចំណាត់ថ្នាក់ {rank} ក្នុងការប្រឡង");
        req.setStudentIds(List.of(1L, 4L));

        // Act
        List<CertificateIssueDto> results = certificateService.batchIssueCertificates(req, "director");

        // Assert
        assertEquals(2, results.size());

        CertificateIssueDto cert1 = results.get(0);
        CertificateIssueDto cert2 = results.get(1);

        // ផ្ទៀងផ្ទាត់លេខស៊េរីរត់ស្វ័យប្រវត្តិ
        assertEquals("CERT-" + LocalDate.now().getYear() + "-0001", cert1.getSerialNo());
        assertEquals("CERT-" + LocalDate.now().getYear() + "-0002", cert2.getSerialNo());

        // ផ្ទៀងផ្ទាត់ការដោះស្រាយចំណាត់ថ្នាក់ក្នុង Reason
        assertEquals("ទទួលបានចំណាត់ថ្នាក់ លេខ ១ ក្នុងការប្រឡង", cert1.getReason());
        assertEquals("ទទួលបានចំណាត់ថ្នាក់ លេខ ១ ក្នុងការប្រឡង", cert2.getReason());

        // ផ្ទៀងផ្ទាត់អត្ថបទប័ណ្ណសរសើរពេញលេញ
        assertNotNull(cert1.getTextResolved());
        assertTrue(cert1.getTextResolved().contains("ស៊ុន វិសាល"));
        assertTrue(cert1.getTextResolved().contains("ថ្នាក់ទី ៧ក"));
        assertTrue(cert1.getTextResolved().contains("ទទួលបានចំណាត់ថ្នាក់ លេខ ១"));

        verify(certificateIssueRepository, times(2)).save(any(CertificateIssue.class));
        verify(auditLogService, times(2)).record(eq("ISSUE_CERTIFICATE"), eq("CERTIFICATE_ISSUE"), anyString(), anyString(), isNull(), anyString(), eq("director"), isNull(), eq(1L));
    }

    @Test
    @DisplayName("មើលគំរូប័ណ្ណសរសើរផ្ទាល់ (Live Preview) ដោះស្រាយ Placeholders បានត្រឹមត្រូវ")
    void testPreviewCertificate_ResolvesPlaceholders() {
        // Arrange
        when(certificateTemplateRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(template));
        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student1));
        when(examRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(exam));
        when(enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(eq(1L), eq("ACTIVE"), eq(0)))
                .thenReturn(Optional.of(enrollment1));

        SchoolInfo info = new SchoolInfo();
        info.setNameKm("សាលារៀន ជំនាន់ថ្មី");
        info.setDirectorName("ឯកឧត្តម បណ្ឌិត នាយកសាលា");
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.of(info));

        CertificatePreviewRequest req = new CertificatePreviewRequest();
        req.setTemplateId(1L);
        req.setStudentId(1L);
        req.setExamId(1L);
        req.setReason("ចំណាត់ថ្នាក់លេខ ១");

        // Act
        CertificateIssueDto preview = certificateService.previewCertificate(req);

        // Assert
        assertNotNull(preview);
        assertEquals("ប័ណ្ណសរសើរ", preview.getTitleKm());
        assertEquals("ស៊ុន វិសាល", preview.getStudentNameKm());
        assertEquals("ថ្នាក់ទី ៧ក", preview.getClassName());
        assertEquals("សាលារៀន ជំនាន់ថ្មី", preview.getSchoolNameKm());
        assertEquals("ឯកឧត្តម បណ្ឌិត នាយកសាលា", preview.getDirectorName());
        assertTrue(preview.getTextResolved().contains("ស៊ុន វិសាល"));
        assertTrue(preview.getTextResolved().contains("ចំណាត់ថ្នាក់លេខ ១"));
        assertTrue(preview.getTextResolved().contains("ថ្នាក់ទី ៧ក"));
    }
}
