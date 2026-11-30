package com.school;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserLoginHistoryRepository loginHistoryRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.school.common.security.PasswordPolicyValidator passwordPolicyValidator;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
            sysUserRepository,
            roleRepository,
            loginHistoryRepository,
            auditLogService,
            passwordEncoder,
            passwordPolicyValidator
        );
    }

    @Test
    @DisplayName("តេស្តការបង្កើតអ្នកប្រើប្រាស់ថ្មីដោយជោគជ័យ")
    void testCreateUserSuccess() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("teacher1");
        request.setPassword("Teacher@123");
        request.setFullNameKh("ស៊ុន វណ្ណា");
        request.setFullNameEn("Sun Vanna");
        request.setEmail("vanna@school.com");
        request.setRoleCodes(Set.of("TEACHER"));

        Role teacherRole = new Role("TEACHER", "គ្រូបង្រៀន", "Teacher", "");
        when(sysUserRepository.existsByUsernameAndIsDeleted("teacher1", 0)).thenReturn(false);
        when(roleRepository.findByCodeAndIsDeleted("TEACHER", 0)).thenReturn(Optional.of(teacherRole));
        when(passwordEncoder.encode("Teacher@123")).thenReturn("encoded_pass");

        when(sysUserRepository.save(any(SysUser.class))).thenAnswer(invocation -> {
            SysUser u = invocation.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDto result = userService.createUser(request, "developer", "127.0.0.1");

        assertNotNull(result);
        assertEquals("teacher1", result.getUsername());
        assertEquals("ស៊ុន វណ្ណា", result.getFullNameKh());
        verify(sysUserRepository, times(1)).save(any(SysUser.class));
        verify(auditLogService, times(1)).record(eq("CREATE"), eq("SYS_USER"), eq("10"), anyString(), isNull(), eq("teacher1"), eq("developer"), eq("127.0.0.1"), any());
    }

    @Test
    @DisplayName("តេស្តបដិសេធនៅពេលបង្កើតគណនីដែលឈ្មោះ Username ជាន់គ្នា")
    void testCreateUserDuplicateUsernameThrowsException() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("developer");
        when(sysUserRepository.existsByUsernameAndIsDeleted("developer", 0)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(request, "developer", "127.0.0.1"));
        verify(sysUserRepository, never()).save(any());
    }

    @Test
    @DisplayName("តេស្តការបិទ/បើកដំណើរការគណនី (Toggle Status)")
    void testToggleStatus() {
        SysUser user = new SysUser();
        user.setId(5L);
        user.setUsername("teacher2");
        user.setIsActive(1);
        user.setIsDeleted(0);

        when(sysUserRepository.findById(5L)).thenReturn(Optional.of(user));
        when(sysUserRepository.save(any(SysUser.class))).thenReturn(user);

        UserDto result = userService.toggleUserStatus(5L, "developer", "127.0.0.1");

        assertNotNull(result);
        assertEquals(0, user.getIsActive());
        verify(auditLogService, times(1)).record(eq("DEACTIVATE"), eq("SYS_USER"), eq("5"), anyString(), isNull(), eq("0"), eq("developer"), eq("127.0.0.1"), any());
    }

    @Test
    @DisplayName("តេស្តការលុបអ្នកប្រើប្រាស់តាមទម្រង់ Soft Delete (is_deleted = 1)")
    void testSoftDeleteUser() {
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("old_user");
        user.setIsDeleted(0);

        when(sysUserRepository.findById(7L)).thenReturn(Optional.of(user));
        when(sysUserRepository.save(any(SysUser.class))).thenReturn(user);

        userService.deleteUser(7L, "developer", "127.0.0.1");

        assertEquals(1, user.getIsDeleted());
        verify(auditLogService, times(1)).record(eq("DELETE"), eq("SYS_USER"), eq("7"), anyString(), isNull(), eq("1"), eq("developer"), eq("127.0.0.1"), any());
    }
}
