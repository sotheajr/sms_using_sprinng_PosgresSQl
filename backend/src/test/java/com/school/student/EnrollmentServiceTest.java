package com.school.student;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.student.dto.CreateEnrollmentRequest;
import com.school.student.dto.EnrollmentDto;
import com.school.student.dto.TransferStudentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Student mockStudent;
    private SchoolClass mockClass;
    private AcademicYear mockYear;

    @BeforeEach
    void setUp() {
        mockStudent = new Student();
        mockStudent.setId(1L);
        mockStudent.setCode("STU-2026-0001");
        mockStudent.setNameKm("សុខ ចាន់ដារ៉ា");
        mockStudent.setNameEn("Sok Chandara");
        mockStudent.setGender("MALE");
        mockStudent.setStatus("ACTIVE");

        mockClass = new SchoolClass();
        mockClass.setId(10L);
        mockClass.setName("ថ្នាក់ទី ៧ក");
        mockClass.setCapacity(30);
        mockClass.setBranchId(1L);

        mockYear = new AcademicYear();
        mockYear.setId(100L);
        mockYear.setName("២០២៥-២០២៦");
        mockYear.setIsCurrent(1);
    }

    @Test
    @DisplayName("ចុះឈ្មោះសិស្សជោគជ័យ - ពេលថ្នាក់មានចំណុះទំនេរ និងមិនទាន់បានចុះឈ្មោះក្នុងឆ្នាំនោះ")
    void testEnrollStudent_Success() {
        CreateEnrollmentRequest request = new CreateEnrollmentRequest();
        request.setStudentId(1L);
        request.setClassId(10L);
        request.setAcademicYearId(100L);
        request.setEnrolledDate(LocalDate.now());

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockStudent));
        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(mockClass));
        when(academicYearRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(mockYear));

        // Capacity check: current active count is 20 < 30
        when(enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0)).thenReturn(20L);
        // Duplicate check: not enrolled yet
        when(enrollmentRepository.findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(1L, 100L, "ACTIVE", 0))
                .thenReturn(Optional.empty());

        Enrollment savedEnrollment = new Enrollment();
        savedEnrollment.setId(50L);
        savedEnrollment.setStudent(mockStudent);
        savedEnrollment.setSchoolClass(mockClass);
        savedEnrollment.setAcademicYear(mockYear);
        savedEnrollment.setStatus("ACTIVE");
        savedEnrollment.setEnrolledDate(LocalDate.now());

        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(savedEnrollment);

        EnrollmentDto result = enrollmentService.enrollStudent(request);

        assertNotNull(result);
        assertEquals(50L, result.getId());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals(1L, result.getStudentId());
        assertEquals(10L, result.getClassId());
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("បដិសេធការចុះឈ្មោះពេលថ្នាក់រៀនពេញចំណុះ (Class Capacity Full Rejection)")
    void testEnrollStudent_CapacityFull_ThrowsException() {
        CreateEnrollmentRequest request = new CreateEnrollmentRequest();
        request.setStudentId(1L);
        request.setClassId(10L);
        request.setAcademicYearId(100L);

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockStudent));
        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(mockClass));
        when(academicYearRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(mockYear));

        // Capacity check: 30 / 30 full
        when(enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0)).thenReturn(30L);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> enrollmentService.enrollStudent(request));
        assertTrue(ex.getMessage().contains("ពេញចំណុះហើយ"));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("បដិសេធការចុះឈ្មោះពីរដងក្នុងឆ្នាំសិក្សាតែមួយ (One Active Enrollment per Year Rejection)")
    void testEnrollStudent_DuplicateYear_ThrowsException() {
        CreateEnrollmentRequest request = new CreateEnrollmentRequest();
        request.setStudentId(1L);
        request.setClassId(10L);
        request.setAcademicYearId(100L);

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockStudent));
        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(mockClass));
        when(academicYearRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(mockYear));

        // Capacity check passes (5 < 30)
        when(enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0)).thenReturn(5L);

        // Already enrolled actively in that year
        Enrollment existing = new Enrollment();
        existing.setId(25L);
        existing.setSchoolClass(mockClass);
        existing.setStatus("ACTIVE");
        when(enrollmentRepository.findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(1L, 100L, "ACTIVE", 0))
                .thenReturn(Optional.of(existing));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> enrollmentService.enrollStudent(request));
        assertTrue(ex.getMessage().contains("មិនអាចចុះឈ្មោះពីរដងក្នុងឆ្នាំតែមួយបានឡើយ"));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("ផ្ទេរសិស្សទៅថ្នាក់ថ្មីរក្សាប្រវត្តិ (Transfer Student Preserves History)")
    void testTransferStudent_Success() {
        SchoolClass targetClass = new SchoolClass();
        targetClass.setId(11L);
        targetClass.setName("ថ្នាក់ទី ៧ខ");
        targetClass.setCapacity(30);
        targetClass.setBranchId(1L);
        targetClass.setAcademicYear(mockYear);

        TransferStudentRequest request = new TransferStudentRequest();
        request.setStudentId(1L);
        request.setTargetClassId(11L);
        request.setReason("សុំប្តូរវេនសិក្សា");

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mockStudent));
        when(schoolClassRepository.findByIdAndIsDeleted(11L, 0)).thenReturn(Optional.of(targetClass));

        // Target class capacity has space
        when(enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(11L, "ACTIVE", 0)).thenReturn(10L);

        // Current active enrollment in class 10
        Enrollment currentEnrollment = new Enrollment();
        currentEnrollment.setId(40L);
        currentEnrollment.setStudent(mockStudent);
        currentEnrollment.setSchoolClass(mockClass);
        currentEnrollment.setAcademicYear(mockYear);
        currentEnrollment.setStatus("ACTIVE");

        when(enrollmentRepository.findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(1L, 100L, "ACTIVE", 0))
                .thenReturn(Optional.of(currentEnrollment));

        Enrollment newEnrollment = new Enrollment();
        newEnrollment.setId(41L);
        newEnrollment.setStudent(mockStudent);
        newEnrollment.setSchoolClass(targetClass);
        newEnrollment.setAcademicYear(mockYear);
        newEnrollment.setStatus("ACTIVE");
        newEnrollment.setEnrolledDate(LocalDate.now());

        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(newEnrollment);

        EnrollmentDto result = enrollmentService.transferStudent(request);

        assertNotNull(result);
        assertEquals(41L, result.getId());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals(11L, result.getClassId());

        // Verify old enrollment was updated to TRANSFERRED
        assertEquals("TRANSFERRED", currentEnrollment.getStatus());
        verify(enrollmentRepository, times(2)).save(any(Enrollment.class));
    }
}
