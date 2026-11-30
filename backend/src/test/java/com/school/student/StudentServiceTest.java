package com.school.student;

import com.school.common.audit.AuditLogService;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.branch.BranchRepository;
import com.school.student.dto.CreateGuardianRequest;
import com.school.student.dto.CreateStudentRequest;
import com.school.student.dto.StudentDetailDto;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GuardianRepository guardianRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private EnrollmentService enrollmentService;

    @Mock
    private IdCardIssueRepository idCardIssueRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private StudentService studentService;

    @Test
    @DisplayName("បង្កើតលេខកូដសិស្សស្វ័យប្រវត្តិតាមទម្រង់ STU-YYYY-XXXX (Auto Student Code Generation)")
    void testGenerateStudentCode() {
        int year = LocalDate.now().getYear();
        String yearPrefix = String.valueOf(year);

        // Case 1: First student in year
        when(studentRepository.findMaxCodeForYearPrefix(yearPrefix)).thenReturn(null);
        String code1 = studentService.generateStudentCode();
        assertEquals(String.format("STU-%d-0001", year), code1);

        // Case 2: Consecutive sequence
        when(studentRepository.findMaxCodeForYearPrefix(yearPrefix)).thenReturn(String.format("STU-%d-0009", year));
        String code2 = studentService.generateStudentCode();
        assertEquals(String.format("STU-%d-0010", year), code2);
    }

    @Test
    @DisplayName("បង្កើតសិស្សថ្មីជាមួយអាណាព្យាបាលជោគជ័យ (Create Student with Guardians)")
    void testCreateStudent_Success() {
        CreateStudentRequest req = new CreateStudentRequest();
        req.setNameKm("គង់ វិបុល");
        req.setNameEn("Kong Vibol");
        req.setGender("MALE");
        req.setDob(LocalDate.of(2012, 5, 20));

        CreateGuardianRequest gReq = new CreateGuardianRequest();
        gReq.setName("គង់ សម្បត្តិ");
        gReq.setRelation("ឪពុក");
        gReq.setPhone("012334455");
        gReq.setIsPrimary(1);
        req.setGuardians(List.of(gReq));

        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setId(101L);
            return s;
        });

        when(studentRepository.findByIdAndIsDeleted(101L, 0)).thenAnswer(inv -> {
            Student s = new Student();
            s.setId(101L);
            s.setCode("STU-2026-0001");
            s.setNameKm("គង់ វិបុល");
            s.setGender("MALE");
            s.setDob(LocalDate.of(2012, 5, 20));
            return Optional.of(s);
        });

        StudentDetailDto result = studentService.createStudent(req, "admin", "127.0.0.1");

        assertNotNull(result);
        assertEquals("គង់ វិបុល", result.getStudent().getNameKm());
        verify(studentRepository, times(1)).save(any(Student.class));
        verify(guardianRepository, times(1)).save(any(Guardian.class));
        verify(auditLogService, times(1)).record(
                eq("CREATE"), eq("STUDENT"), eq("101"), anyString(), isNull(), anyString(), eq("admin"), eq("127.0.0.1"), any()
        );
    }

    @Test
    @DisplayName("បដិសេធពេលបញ្ចូលអត្តលេខស្ទួនដែលមានរួចហើយក្នុងប្រព័ន្ធ")
    void testCreateStudent_DuplicateCode_ThrowsException() {
        CreateStudentRequest req = new CreateStudentRequest();
        req.setCode("STU-2026-0001");
        req.setNameKm("សុខ ចាន់ដារ៉ា");
        req.setGender("MALE");
        req.setDob(LocalDate.of(2012, 5, 20));

        when(studentRepository.existsByCodeIgnoreCaseAndIsDeleted("STU-2026-0001", 0)).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                studentService.createStudent(req, "admin", "127.0.0.1"));
        assertTrue(ex.getMessage().contains("មានរួចហើយក្នុងប្រព័ន្ធ"));
    }
}
