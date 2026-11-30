package com.school.letter;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.letter.dto.IssueLetterRequest;
import com.school.letter.dto.LetterIssueDto;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LetterServiceTest {

    @Mock
    private LetterTemplateRepository templateRepository;

    @Mock
    private LetterIssueRepository issueRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private SchoolInfoRepository schoolInfoRepository;

    @InjectMocks
    private LetterService letterService;

    private LetterTemplate template;
    private Student student;
    private SysUser user;

    @BeforeEach
    void setUp() {
        template = new LetterTemplate();
        template.setCode("TMPL-CERT-01");
        template.setType("CERTIFICATE_OF_STUDY");
        template.setTitleKm("លិខិតបញ្ជាក់ការសិក្សា");
        template.setBodyKm("សូមបញ្ជាក់ថា សិស្សឈ្មោះ៖ {{student_name}} អត្តលេខ៖ {{student_code}} រៀននៅសាលា {{school_name}}។");
        template.setIsActive(1);
        template.setBranchId(1L);

        student = new Student();
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");
        student.setGender("MALE");
        student.setDob(LocalDate.of(2010, 5, 15));

        user = new SysUser();
        user.setUsername("developer");
        user.setFullNameKh("អ្នកគ្រប់គ្រងប្រព័ន្ធ");
    }

    @Test
    void testIssueLetterSuccess_WithSequentialNumberAndSnapshot() {
        when(templateRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(template));
        when(studentRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(student));
        when(enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(student.getId(), "ACTIVE", 0))
                .thenReturn(Optional.empty());
        when(schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)).thenReturn(Optional.empty());
        when(issueRepository.getNextLetterNoSeq()).thenReturn(5L);

        when(issueRepository.save(any(LetterIssue.class))).thenAnswer(inv -> {
            LetterIssue saved = inv.getArgument(0);
            return saved;
        });

        IssueLetterRequest req = new IssueLetterRequest();
        req.setTemplateId(1L);
        req.setStudentId(10L);

        LetterIssueDto result = letterService.issueLetter(req, 1L, user);

        assertNotNull(result);
        assertEquals(String.format("005/%d", LocalDate.now().getYear()), result.getLetterNo());
        assertTrue(result.getContentSnapshot().contains("កែវ វិចិត្រ"));
        assertTrue(result.getContentSnapshot().contains("STU-2026-0001"));
        assertEquals("ISSUED", result.getStatus());
        verify(issueRepository, times(1)).save(any(LetterIssue.class));
    }
}
