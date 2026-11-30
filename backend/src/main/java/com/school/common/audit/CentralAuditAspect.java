package com.school.common.audit;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.school.auth.AuthResponse;
import com.school.auth.LoginRequest;
import com.school.common.security.UserPrincipal;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import com.school.user.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * យន្តការកណ្តាលសម្រាប់កត់ត្រាសវនកម្មស្វ័យប្រវត្ត (Central AOP Audit Aspect)
 * ចាប់យកប្រតិបត្តិការ Create, Update, Delete, Login, Logout, Login Failed និង Approvals
 */
@Aspect
@Component
public class CentralAuditAspect {

    private static final Logger log = LoggerFactory.getLogger(CentralAuditAspect.class);

    private final AuditLogService auditLogService;
    private final SysUserRepository sysUserRepository;
    private final ObjectMapper objectMapper;

    public CentralAuditAspect(AuditLogService auditLogService, SysUserRepository sysUserRepository) {
        this.auditLogService = auditLogService;
        this.sysUserRepository = sysUserRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    // =========================================================================
    // 1. AUTHENTICATION: LOGIN & LOGIN_FAILED
    // =========================================================================
    @Around("execution(* com.school.auth.AuthService.login(..))")
    public Object auditLogin(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        LoginRequest request = args.length > 0 && args[0] instanceof LoginRequest ? (LoginRequest) args[0] : null;
        HttpServletRequest httpRequest = args.length > 1 && args[1] instanceof HttpServletRequest ? (HttpServletRequest) args[1] : getCurrentHttpRequest();

        String username = request != null && request.getUsername() != null ? request.getUsername().trim() : "UNKNOWN";
        String clientIp = extractClientIp(httpRequest);
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : null;

        try {
            Object result = pjp.proceed();
            if (result instanceof AuthResponse authResponse && authResponse.getUser() != null) {
                Long userId = authResponse.getUser().getId();
                String userJson = toJson(authResponse.getUser());
                auditLogService.recordDirect(
                        userId,
                        authResponse.getUser().getUsername(),
                        "LOGIN",
                        "SYS_USER",
                        String.valueOf(userId),
                        "ចូលប្រើប្រាស់ប្រព័ន្ធជោគជ័យ៖ " + authResponse.getUser().getUsername(),
                        null,
                        userJson,
                        clientIp,
                        userAgent,
                        authResponse.getUser().getBranchId()
                );
            }
            return result;
        } catch (Throwable ex) {
            // Record LOGIN_FAILED in separate transaction
            Map<String, Object> failurePayload = new HashMap<>();
            failurePayload.put("attemptedUsername", username);
            failurePayload.put("error", ex.getMessage());
            failurePayload.put("timestamp", LocalDateTime.now().toString());

            auditLogService.recordDirect(
                    null,
                    username,
                    "LOGIN_FAILED",
                    "SYS_USER",
                    null,
                    "ចូលប្រើប្រាស់មិនជោគជ័យ (" + username + ")៖ " + ex.getMessage(),
                    null,
                    toJson(failurePayload),
                    clientIp,
                    userAgent,
                    1L
            );
            throw ex;
        }
    }

    // =========================================================================
    // 2. AUTHENTICATION: LOGOUT
    // =========================================================================
    @AfterReturning("execution(* com.school.auth.AuthService.logout(..))")
    public void auditLogout(JoinPoint jp) {
        Object[] args = jp.getArgs();
        String username = args.length > 0 && args[0] != null ? args[0].toString() : getCurrentUsername();
        HttpServletRequest httpRequest = args.length > 1 && args[1] instanceof HttpServletRequest ? (HttpServletRequest) args[1] : getCurrentHttpRequest();

        String clientIp = extractClientIp(httpRequest);
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : null;

        auditLogService.recordDirect(
                getCurrentUserId(),
                username,
                "LOGOUT",
                "SYS_USER",
                null,
                "ចាកចេញពីប្រព័ន្ធ៖ " + username,
                null,
                null,
                clientIp,
                userAgent,
                1L
        );
    }

    // =========================================================================
    // 3. USER MANAGEMENT: CREATE USER
    // =========================================================================
    @Around("execution(* com.school.user.UserService.createUser(..))")
    public Object auditCreateUser(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed();
        if (result instanceof UserDto userDto) {
            String newJson = toJson(userDto);
            auditLogService.recordDirect(
                    userDto.getId(),
                    getCurrentUsername(),
                    "CREATE",
                    "SYS_USER",
                    String.valueOf(userDto.getId()),
                    "បង្កើតគណនីអ្នកប្រើប្រាស់ថ្មី: " + userDto.getUsername() + " (" + userDto.getFullNameKh() + ")",
                    null,
                    newJson,
                    getCurrentClientIp(),
                    getCurrentUserAgent(),
                    userDto.getBranchId()
            );
        }
        return result;
    }

    // =========================================================================
    // 4. USER MANAGEMENT: UPDATE USER
    // =========================================================================
    @Around("execution(* com.school.user.UserService.updateUser(..))")
    public Object auditUpdateUser(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        Long userId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;

        // Capture previous state
        String oldJson = null;
        if (userId != null) {
            try {
                SysUser oldUser = sysUserRepository.findById(userId).orElse(null);
                if (oldUser != null) {
                    oldJson = toJson(UserDto.fromEntity(oldUser));
                }
            } catch (Exception e) {
                log.warn("Failed to capture old user state for audit: {}", e.getMessage());
            }
        }

        Object result = pjp.proceed();

        if (result instanceof UserDto newDto) {
            String newJson = toJson(newDto);
            auditLogService.recordDirect(
                    newDto.getId(),
                    getCurrentUsername(),
                    "UPDATE",
                    "SYS_USER",
                    String.valueOf(newDto.getId()),
                    "កែប្រែព័ត៌មានគណនី: " + newDto.getUsername() + " (" + newDto.getFullNameKh() + ")",
                    oldJson,
                    newJson,
                    getCurrentClientIp(),
                    getCurrentUserAgent(),
                    newDto.getBranchId()
            );
        }
        return result;
    }

    // =========================================================================
    // 5. USER MANAGEMENT: DELETE USER
    // =========================================================================
    @Around("execution(* com.school.user.UserService.deleteUser(..))")
    public Object auditDeleteUser(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        Long userId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;

        String oldJson = null;
        String username = "ID:" + userId;
        Long branchId = 1L;
        if (userId != null) {
            try {
                SysUser oldUser = sysUserRepository.findById(userId).orElse(null);
                if (oldUser != null) {
                    username = oldUser.getUsername();
                    branchId = oldUser.getBranchId();
                    oldJson = toJson(UserDto.fromEntity(oldUser));
                }
            } catch (Exception e) {
                log.warn("Failed to capture deleted user state: {}", e.getMessage());
            }
        }

        Object result = pjp.proceed();

        auditLogService.recordDirect(
                userId,
                getCurrentUsername(),
                "DELETE",
                "SYS_USER",
                String.valueOf(userId),
                "លុបគណនីអ្នកប្រើប្រាស់: " + username,
                oldJson,
                null,
                getCurrentClientIp(),
                getCurrentUserAgent(),
                branchId
        );
        return result;
    }

    // =========================================================================
    // 6. USER MANAGEMENT: TOGGLE USER STATUS
    // =========================================================================
    @Around("execution(* com.school.user.UserService.toggleUserStatus(..))")
    public Object auditToggleUserStatus(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        Long userId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;

        String oldJson = null;
        if (userId != null) {
            try {
                SysUser oldUser = sysUserRepository.findById(userId).orElse(null);
                if (oldUser != null) {
                    oldJson = toJson(UserDto.fromEntity(oldUser));
                }
            } catch (Exception e) {
                log.warn("Failed to capture user state before toggle: {}", e.getMessage());
            }
        }

        Object result = pjp.proceed();

        if (result instanceof UserDto newDto) {
            String newJson = toJson(newDto);
            String action = (newDto.getIsActive() != null && newDto.getIsActive() == 1) ? "UPDATE" : "UPDATE";
            String detail = (newDto.getIsActive() != null && newDto.getIsActive() == 1 ? "បើកដំណើរការ" : "ផ្អាកដំណើរការ")
                    + " គណនី " + newDto.getUsername();
            auditLogService.recordDirect(
                    newDto.getId(),
                    getCurrentUsername(),
                    action,
                    "SYS_USER",
                    String.valueOf(newDto.getId()),
                    detail,
                    oldJson,
                    newJson,
                    getCurrentClientIp(),
                    getCurrentUserAgent(),
                    newDto.getBranchId()
            );
        }
        return result;
    }

    // =========================================================================
    // 7. GENERIC @Audited ANNOTATION INTERCEPTOR
    // =========================================================================
    @Around("@annotation(audited)")
    public Object auditAnnotatedMethod(ProceedingJoinPoint pjp, Audited audited) throws Throwable {
        Object result = pjp.proceed();
        try {
            String action = audited.action();
            String table = audited.table();
            String detailKh = audited.detailKh();
            String newJson = result != null ? toJson(result) : null;

            auditLogService.recordDirect(
                    getCurrentUserId(),
                    getCurrentUsername(),
                    action != null && !action.isEmpty() ? action : "UPDATE",
                    table != null && !table.isEmpty() ? table : "GENERAL",
                    null,
                    detailKh != null && !detailKh.isEmpty() ? detailKh : "ប្រតិបត្តិការលើ " + table,
                    null,
                    newJson,
                    getCurrentClientIp(),
                    getCurrentUserAgent(),
                    1L
            );
        } catch (Exception e) {
            log.warn("Failed to log @Audited execution: {}", e.getMessage());
        }
        return result;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================
    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("Failed to serialize object to JSON: {}", e.getMessage());
            return obj.toString();
        }
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return auth.getName();
        }
        return "SYSTEM";
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            if (auth.getPrincipal() instanceof UserPrincipal principal) {
                return principal.getId();
            }
        }
        return null;
    }

    private HttpServletRequest getCurrentHttpRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getCurrentClientIp() {
        return extractClientIp(getCurrentHttpRequest());
    }

    private String extractClientIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isEmpty()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "UNKNOWN";
    }

    private String getCurrentUserAgent() {
        HttpServletRequest request = getCurrentHttpRequest();
        if (request != null) {
            String ua = request.getHeader("User-Agent");
            if (ua != null && ua.length() > 500) {
                return ua.substring(0, 500);
            }
            return ua;
        }
        return null;
    }
}
