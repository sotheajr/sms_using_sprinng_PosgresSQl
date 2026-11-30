package com.school;

import com.school.auth.AuthResponse;
import com.school.auth.AuthService;
import com.school.auth.LoginRequest;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.AccountLockedException;
import com.school.common.exception.BadRequestException;
import com.school.common.security.JwtTokenProvider;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private UserLoginHistoryRepository loginHistoryRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private com.school.common.security.LoginRateLimiter loginRateLimiter;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            sysUserRepository,
            loginHistoryRepository,
            auditLogService,
            passwordEncoder,
            jwtTokenProvider,
            loginRateLimiter
        );
    }

    @Test
    @DisplayName("តេស្តការចូលជោគជ័យ និងបង្កើត Access Token")
    void testLoginSuccess() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("developer");
        user.setPasswordHash("hashed_pwd");
        user.setFullNameKh("អ្នកគ្រប់គ្រងបច្ចេកទេស");
        user.setIsActive(1);
        user.setIsLocked(0);
        user.setFailedLoginAttempts(0);

        Role role = new Role("DEVELOPER", "អ្នកអភិវឌ្ឍន៍ប្រព័ន្ធ", "Developer", "");
        user.setRoles(Set.of(role));

        when(sysUserRepository.findByUsernameAndIsDeleted("developer", 0)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Developer@123", "hashed_pwd")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("mock_access_token");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("mock_refresh_token");
        when(jwtTokenProvider.getExpirationMs()).thenReturn(86400000L);

        LoginRequest request = new LoginRequest("developer", "Developer@123");
        AuthResponse response = authService.login(request, null);

        assertNotNull(response);
        assertEquals("mock_access_token", response.getAccessToken());
        assertEquals("mock_refresh_token", response.getRefreshToken());
        assertEquals(0, user.getFailedLoginAttempts());
        verify(sysUserRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("តេស្តការបញ្ចូលពាក្យសម្ងាត់ខុស និងកើនចំនួន Failed attempts")
    void testLoginFailedPassword() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("developer");
        user.setPasswordHash("hashed_pwd");
        user.setIsActive(1);
        user.setIsLocked(0);
        user.setFailedLoginAttempts(2);

        when(sysUserRepository.findByUsernameAndIsDeleted("developer", 0)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword", "hashed_pwd")).thenReturn(false);

        LoginRequest request = new LoginRequest("developer", "WrongPassword");
        assertThrows(BadRequestException.class, () -> authService.login(request, null));

        assertEquals(3, user.getFailedLoginAttempts());
        verify(sysUserRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("តេស្តការបញ្ចូលពាក្យសម្ងាត់ខុសលើកទី ៥ នាំឱ្យចាក់សោរគណនី (Lock Account)")
    void testLoginLocksAccountAfter5Attempts() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("developer");
        user.setPasswordHash("hashed_pwd");
        user.setIsActive(1);
        user.setIsLocked(0);
        user.setFailedLoginAttempts(4);

        when(sysUserRepository.findByUsernameAndIsDeleted("developer", 0)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword", "hashed_pwd")).thenReturn(false);

        LoginRequest request = new LoginRequest("developer", "WrongPassword");
        assertThrows(AccountLockedException.class, () -> authService.login(request, null));

        assertEquals(5, user.getFailedLoginAttempts());
        assertEquals(1, user.getIsLocked());
        assertNotNull(user.getLockedAt());
        verify(sysUserRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("តេស្តគណនីដែលត្រូវចាក់សោរ មិនអនុញ្ញាតឱ្យចូលឡើយ")
    void testLockedAccountCannotLogin() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("developer");
        user.setIsActive(1);
        user.setIsLocked(1);

        when(sysUserRepository.findByUsernameAndIsDeleted("developer", 0)).thenReturn(Optional.of(user));

        LoginRequest request = new LoginRequest("developer", "Developer@123");
        assertThrows(AccountLockedException.class, () -> authService.login(request, null));
    }
}
