package com.school.user;

import com.school.common.audit.AuditLogService;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * សេវាកម្មគ្រប់គ្រងអ្នកប្រើប្រាស់ (User Management Service)
 */
@Service
public class UserService {

    private final SysUserRepository sysUserRepository;
    private final RoleRepository roleRepository;
    private final UserLoginHistoryRepository loginHistoryRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final com.school.common.security.PasswordPolicyValidator passwordPolicyValidator;

    public UserService(SysUserRepository sysUserRepository,
                       RoleRepository roleRepository,
                       UserLoginHistoryRepository loginHistoryRepository,
                       AuditLogService auditLogService,
                       PasswordEncoder passwordEncoder,
                       com.school.common.security.PasswordPolicyValidator passwordPolicyValidator) {
        this.sysUserRepository = sysUserRepository;
        this.roleRepository = roleRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicyValidator = passwordPolicyValidator;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> searchUsers(String search, String roleCode, Integer isActive,
                                            int page, int size, String sortField, String sortDir) {
        Sort sort = Sort.by(sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
            sortField != null && !sortField.trim().isEmpty() ? sortField : "id");
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<SysUser> userPage = sysUserRepository.searchUsers(
            search != null ? search.trim() : null,
            roleCode != null ? roleCode.trim() : null,
            isActive,
            pageable
        );

        List<UserDto> dtos = userPage.getContent().stream()
            .map(UserDto::fromEntity)
            .collect(Collectors.toList());

        return new PageResponse<>(
            dtos,
            userPage.getNumber(),
            userPage.getSize(),
            userPage.getTotalElements(),
            userPage.getTotalPages(),
            userPage.isLast(),
            userPage.isFirst()
        );
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));
        return UserDto.fromEntity(user);
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request, String performedBy, String clientIp) {
        if (sysUserRepository.existsByUsernameAndIsDeleted(request.getUsername().trim(), 0)) {
            throw new BadRequestException("ឈ្មោះគណនី '" + request.getUsername() + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        passwordPolicyValidator.validatePassword(request.getPassword());

        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullNameKh(request.getFullNameKh().trim());
        user.setFullNameEn(request.getFullNameEn() != null ? request.getFullNameEn().trim() : null);
        user.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        user.setPhoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null);
        user.setBranchId(request.getBranchId() != null ? request.getBranchId() : 1L);
        user.setIsActive(1);
        user.setIsLocked(0);
        user.setFailedLoginAttempts(0);
        user.setCreatedBy(performedBy);
        user.setUpdatedBy(performedBy);

        Set<Role> roles = new HashSet<>();
        for (String code : request.getRoleCodes()) {
            Role role = roleRepository.findByCodeAndIsDeleted(code, 0)
                .orElseThrow(() -> new ResourceNotFoundException("តួនាទី", code));
            roles.add(role);
        }
        user.setRoles(roles);

        SysUser saved = sysUserRepository.save(user);
        auditLogService.record("CREATE", "SYS_USER", String.valueOf(saved.getId()),
                "បង្កើតគណនីអ្នកប្រើប្រាស់ថ្មី: " + saved.getUsername(), null,
                saved.getUsername(), performedBy, clientIp, saved.getBranchId());
        return UserDto.fromEntity(saved);
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request, String performedBy, String clientIp) {
        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));

        String oldUsername = user.getUsername();

        user.setFullNameKh(request.getFullNameKh().trim());
        user.setFullNameEn(request.getFullNameEn() != null ? request.getFullNameEn().trim() : null);
        user.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        user.setPhoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null);
        if (request.getBranchId() != null) {
            user.setBranchId(request.getBranchId());
        }
        user.setUpdatedBy(performedBy);

        Set<Role> roles = new HashSet<>();
        for (String code : request.getRoleCodes()) {
            Role role = roleRepository.findByCodeAndIsDeleted(code, 0)
                .orElseThrow(() -> new ResourceNotFoundException("តួនាទី", code));
            roles.add(role);
        }
        user.setRoles(roles);

        SysUser updated = sysUserRepository.save(user);
        auditLogService.record("UPDATE", "SYS_USER", String.valueOf(updated.getId()),
                "កែប្រែព័ត៌មានគណនី: " + updated.getUsername(), oldUsername, updated.getUsername(),
                performedBy, clientIp, updated.getBranchId());
        return UserDto.fromEntity(updated);
    }

    @Transactional
    public UserDto toggleUserStatus(Long id, String performedBy, String clientIp) {
        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));

        int newStatus = (user.getIsActive() != null && user.getIsActive() == 1) ? 0 : 1;
        user.setIsActive(newStatus);
        user.setUpdatedBy(performedBy);
        SysUser updated = sysUserRepository.save(user);
        String action = newStatus == 1 ? "ACTIVATE" : "DEACTIVATE";
        auditLogService.record(action, "SYS_USER", String.valueOf(updated.getId()),
                "កែប្រែស្ថាមត្តិគណនី: " + updated.getUsername(), null,
                String.valueOf(newStatus), performedBy, clientIp, updated.getBranchId());

        return UserDto.fromEntity(updated);
    }

    @Transactional
    public UserDto unlockUser(Long id, String performedBy, String clientIp) {
        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));

        user.setIsLocked(0);
        user.setFailedLoginAttempts(0);
        user.setLockedAt(null);
        user.setUpdatedBy(performedBy);
        SysUser updated = sysUserRepository.save(user);

        return UserDto.fromEntity(updated);
    }

    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest request, String performedBy, String clientIp) {
        passwordPolicyValidator.validatePassword(request.getNewPassword());

        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setIsLocked(0);
        user.setFailedLoginAttempts(0);
        user.setLockedAt(null);
        user.setUpdatedBy(performedBy);
        sysUserRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id, String performedBy, String clientIp) {
        SysUser user = sysUserRepository.findById(id)
            .filter(u -> u.getIsDeleted() == 0)
            .orElseThrow(() -> new ResourceNotFoundException("អ្នកប្រើប្រាស់", String.valueOf(id)));

        user.setIsDeleted(1);
        user.setUpdatedBy(performedBy);
        sysUserRepository.save(user);
        auditLogService.record("DELETE", "SYS_USER", String.valueOf(id),
                "លុបគណនីអ្នកប្រើប្រាស់: " + user.getUsername(), null,
                String.valueOf(user.getIsDeleted()), performedBy, clientIp, user.getBranchId());
    }

    @Transactional(readOnly = true)
    public PageResponse<UserLoginHistoryDto> getUserLoginHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserLoginHistory> historyPage = loginHistoryRepository.findByUserIdOrderByLoginTimeDesc(userId, pageable);

        List<UserLoginHistoryDto> dtos = historyPage.getContent().stream()
            .map(UserLoginHistoryDto::fromEntity)
            .collect(Collectors.toList());

        return new PageResponse<>(
            dtos,
            historyPage.getNumber(),
            historyPage.getSize(),
            historyPage.getTotalElements(),
            historyPage.getTotalPages(),
            historyPage.isLast(),
            historyPage.isFirst()
        );
    }

    @Transactional(readOnly = true)
    public List<RoleDto> getAllRoles() {
        return roleRepository.findAllByIsDeletedOrderByCodeAsc(0).stream()
            .map(RoleDto::fromEntity)
            .collect(Collectors.toList());
    }
}
