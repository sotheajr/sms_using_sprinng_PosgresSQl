package com.school.auth;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.AccountLockedException;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.common.security.JwtTokenProvider;
import com.school.common.security.UserPrincipal;
import com.school.user.Role;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import com.school.user.UserLoginHistory;
import com.school.user.UserLoginHistoryRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * សេវាកម្មផ្ទៀងផ្ទាត់ការចូលប្រើប្រាស់ប្រព័ន្ធ (Authentication Service)
 */
@Service
public class AuthService {

    private final SysUserRepository sysUserRepository;
    private final UserLoginHistoryRepository loginHistoryRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final com.school.common.security.LoginRateLimiter loginRateLimiter;

    public AuthService(SysUserRepository sysUserRepository,
                       UserLoginHistoryRepository loginHistoryRepository,
                       AuditLogService auditLogService,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       com.school.common.security.LoginRateLimiter loginRateLimiter) {
        this.sysUserRepository = sysUserRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.loginRateLimiter = loginRateLimiter;
    }

    @Transactional(noRollbackFor = {BadRequestException.class, AccountLockedException.class})
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        loginRateLimiter.checkRateLimit(clientIp);
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : null;

        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(request.getUsername().trim(), 0)
            .orElse(null);

        if (user == null) {
            recordLoginHistory(null, request.getUsername(), "FAILED", clientIp, userAgent, "រកមិនឃើញគណនីក្នុងប្រព័ន្ធ");
            throw new BadRequestException("ឈ្មោះអ្នកប្រើប្រាស់ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវឡើយ");
        }

        if (user.getIsLocked() != null && user.getIsLocked() == 1) {
            recordLoginHistory(user.getId(), user.getUsername(), "LOCKED", clientIp, userAgent, "គណនីត្រូវបានចាក់សោរ");
            throw new AccountLockedException("គណនីរបស់អ្នកត្រូវបានចាក់សោរបណ្តោះអាសន្ន ដោយសារបញ្ចូលពាក្យសម្ងាត់ខុស ៥ ដង។ សូមទាក់ទងអ្នកគ្រប់គ្រងដើម្បីដោះសោ");
        }

        if (user.getIsActive() != null && user.getIsActive() == 0) {
            recordLoginHistory(user.getId(), user.getUsername(), "FAILED", clientIp, userAgent, "គណនីត្រូវបានផ្អាកដំណើរការ");
            throw new BadRequestException("គណនីនេះត្រូវបានផ្អាកដំណើរការជាបណ្តោះអាសន្ន សូមទាក់ទងរដ្ឋបាលសាលា");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            int failedAttempts = (user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() : 0) + 1;
            user.setFailedLoginAttempts(failedAttempts);

            if (failedAttempts >= 5) {
                user.setIsLocked(1);
                user.setLockedAt(LocalDateTime.now());
                sysUserRepository.save(user);
                recordLoginHistory(user.getId(), user.getUsername(), "LOCKED", clientIp, userAgent, "ព្យាយាមចូលខុសលើស ៥ ដង");
                auditLogService.record("LOCK", "SYS_USER", String.valueOf(user.getId()),
                    "ចាក់សោរគណនី " + user.getUsername() + " ជាស្វ័យប្រវត្តដោយសារបញ្ចូលពាក្យសម្ងាត់ខុស ៥ ដង",
                    null, null, "SYSTEM", clientIp, user.getBranchId());
                throw new AccountLockedException("អ្នកបានបញ្ចូលពាក្យសម្ងាត់ខុស ៥ ដង។ គណនីរបស់អ្នកត្រូវបានចាក់សោរដោយស្វ័យប្រវត្តិ");
            } else {
                sysUserRepository.save(user);
                recordLoginHistory(user.getId(), user.getUsername(), "FAILED", clientIp, userAgent, "ពាក្យសម្ងាត់មិនត្រឹមត្រូវ");
                throw new BadRequestException(String.format("ឈ្មោះអ្នកប្រើប្រាស់ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវឡើយ (ព្យាយាមខុស %d/5 ដង)", failedAttempts));
            }
        }

        // ការចូលជោគជ័យ
        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        sysUserRepository.save(user);

        recordLoginHistory(user.getId(), user.getUsername(), "SUCCESS", clientIp, userAgent, null);

        UserPrincipal principal = UserPrincipal.create(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);

        UserProfileResponse userProfile = toUserProfile(user);

        return new AuthResponse(accessToken, refreshToken, jwtTokenProvider.getExpirationMs(), userProfile);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BadRequestException("Refresh Token គ្មានសុពលភាព ឬផុតកំណត់ហើយ");
        }

        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(username, 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", username));

        if (user.getIsActive() == 0 || user.getIsLocked() == 1) {
            throw new BadRequestException("គណនីនេះត្រូវបានចាក់សោរ ឬផ្អាកដំណើរការ");
        }

        UserPrincipal principal = UserPrincipal.create(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(principal);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(principal);

        return new AuthResponse(newAccessToken, newRefreshToken, jwtTokenProvider.getExpirationMs(), toUserProfile(user));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(String username) {
        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(username, 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", username));
        return toUserProfile(user);
    }

    public void logout(String username, HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        auditLogService.record("LOGOUT", "SYS_USER", null,
            "អ្នកប្រើប្រាស់ " + username + " បានចាកចេញពីប្រព័ន្ធ",
            null, null, username, clientIp, 1L);
    }

    private UserProfileResponse toUserProfile(SysUser user) {
        List<String> roles = user.getRoles().stream()
            .map(Role::getCode)
            .collect(Collectors.toList());

        return new UserProfileResponse(
            user.getId(),
            user.getUsername(),
            user.getFullNameKh(),
            user.getFullNameEn(),
            user.getEmail(),
            user.getPhoneNumber(),
            user.getAvatarUrl(),
            user.getBranchId(),
            roles
        );
    }

    private void recordLoginHistory(Long userId, String username, String status, String ip, String userAgent, String reason) {
        UserLoginHistory history = new UserLoginHistory();
        history.setUserId(userId);
        history.setUsername(username);
        history.setLoginStatus(status);
        history.setIpAddress(ip);
        history.setUserAgent(userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent);
        history.setFailureReason(reason);
        history.setLoginTime(LocalDateTime.now());
        history.setCreatedBy("SYSTEM");
        history.setUpdatedBy("SYSTEM");
        loginHistoryRepository.save(history);
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isEmpty()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
