package com.school;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.file.FileStorageService;
import com.school.institution.branch.Branch;
import com.school.institution.branch.BranchRepository;
import com.school.staff.*;
import com.school.user.Role;
import com.school.user.RoleRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private StaffContractRepository staffContractRepository;

    @Mock
    private StaffEducationRepository staffEducationRepository;

    @Mock
    private StaffExperienceRepository staffExperienceRepository;

    @Mock
    private StaffDocumentRepository staffDocumentRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private StaffService staffService;

    private Staff sampleStaff;
    private Branch sampleBranch;

    @BeforeEach
    void setUp() {
        sampleBranch = new Branch();
        sampleBranch.setId(1L);
        sampleBranch.setNameKm("សាខាទី ១");

        sampleStaff = new Staff();
        sampleStaff.setId(1L);
        sampleStaff.setCode("STF-2026-0001");
        sampleStaff.setNameKm("សុខ ចិន្តា");
        sampleStaff.setGender("MALE");
        sampleStaff.setPhone("012999888");
        sampleStaff.setPosition("TEACHER");
        sampleStaff.setHireDate(LocalDate.of(2024, 1, 15));
        sampleStaff.setStatus("ACTIVE");
        sampleStaff.setBranchId(1L);
    }

    @Test
    @DisplayName("បង្កើតបុគ្គលិក៖ បរាជ័យប្រសិនជាលេខទូរស័ព្ទមានរួចហើយ")
    void createStaff_DuplicatePhone_ThrowsBadRequest() {
        when(staffRepository.existsByPhoneAndIsDeleted("012999888", 0)).thenReturn(true);

        CreateStaffRequest request = new CreateStaffRequest(
                null, "សុខ ចិន្តា", "Sok Chenda", "MALE",
                LocalDate.of(1990, 5, 12), "012999888", "chenda@school.edu.kh",
                "TEACHER", "បឋមសិក្សា", LocalDate.now(), 1L
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                staffService.createStaff(request, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("លេខទូរស័ព្ទ '012999888' នេះមានរួចហើយ"));
        verify(staffRepository, never()).save(any());
    }

    @Test
    @DisplayName("បង្កើតបុគ្គលិក៖ Auto Generate កូដ STF-YYYY-XXXX ប្រសិនបើមិនបានបញ្ចូល")
    void createStaff_AutoGeneratesCode_Succeeds() {
        when(staffRepository.existsByPhoneAndIsDeleted("012111222", 0)).thenReturn(false);
        when(branchRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleBranch));
        when(staffRepository.findMaxCodeForYearPrefix(String.valueOf(LocalDate.now().getYear()))).thenReturn(null);
        when(staffRepository.save(any(Staff.class))).thenAnswer(i -> {
            Staff s = i.getArgument(0);
            s.setId(2L);
            return s;
        });

        CreateStaffRequest request = new CreateStaffRequest(
                "", "កែវ ណារ៉ា", "Keo Nara", "FEMALE",
                LocalDate.of(1995, 3, 20), "012111222", "nara@school.edu.kh",
                "TEACHER", "បឋមសិក្សា", LocalDate.now(), 1L
        );

        StaffDto result = staffService.createStaff(request, "admin", "127.0.0.1");

        assertNotNull(result.code());
        assertTrue(result.code().startsWith("STF-" + LocalDate.now().getYear() + "-0001"));
        verify(staffRepository).save(any(Staff.class));
    }

    @Test
    @DisplayName("បង្កើតគណនីចូលប្រព័ន្ធ៖ បរាជ័យប្រសិនបើបុគ្គលិកមានគណនីរួចហើយ")
    void createLoginAccount_AlreadyHasAccount_ThrowsBadRequest() {
        sampleStaff.setSysUserId(99L);
        when(staffRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleStaff));

        CreateStaffAccountRequest request = new CreateStaffAccountRequest("teacher.sok", "Password@123", "TEACHER");

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                staffService.createLoginAccount(1L, request, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("បុគ្គលិកនេះមានគណនីចូលប្រព័ន្ធរួចរាល់ហើយ"));
    }

    @Test
    @DisplayName("បង្កើតគណនីចូលប្រព័ន្ធ៖ បរាជ័យប្រសិនបើឈ្មោះគណនី (Username) ជាន់គ្នា")
    void createLoginAccount_DuplicateUsername_ThrowsBadRequest() {
        when(staffRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleStaff));
        when(sysUserRepository.existsByUsernameAndIsDeleted("teacher.sok", 0)).thenReturn(true);

        CreateStaffAccountRequest request = new CreateStaffAccountRequest("teacher.sok", "Password@123", "TEACHER");

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                staffService.createLoginAccount(1L, request, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("ឈ្មោះគណនី 'teacher.sok' នេះមានរួចហើយ"));
    }

    @Test
    @DisplayName("បង្កើតគណនីចូលប្រព័ន្ធ៖ ជោគជ័យជាមួយតួនាទី TEACHER និងភ្ជាប់ sysUserId")
    void createLoginAccount_Success() {
        when(staffRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleStaff));
        when(sysUserRepository.existsByUsernameAndIsDeleted("teacher.sok", 0)).thenReturn(false);

        Role teacherRole = new Role();
        teacherRole.setId(4L);
        teacherRole.setCode("TEACHER");
        teacherRole.setNameKh("គ្រូបង្រៀន");
        when(roleRepository.findByCode("TEACHER")).thenReturn(Optional.of(teacherRole));

        when(passwordEncoder.encode("Password@123")).thenReturn("hashedPassword123");
        when(sysUserRepository.save(any(SysUser.class))).thenAnswer(i -> {
            SysUser u = i.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(staffRepository.save(any(Staff.class))).thenAnswer(i -> i.getArgument(0));
        when(branchRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleBranch));

        CreateStaffAccountRequest request = new CreateStaffAccountRequest("teacher.sok", "Password@123", "TEACHER");
        StaffDto result = staffService.createLoginAccount(1L, request, "admin", "127.0.0.1");

        assertNotNull(result);
        assertEquals("teacher.sok", result.sysUsername());
        assertEquals(10L, sampleStaff.getSysUserId());
        verify(sysUserRepository).save(any(SysUser.class));
        verify(staffRepository).save(sampleStaff);
    }
}
