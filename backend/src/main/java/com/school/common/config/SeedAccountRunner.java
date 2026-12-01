package com.school.common.config;

import com.school.user.Role;
import com.school.user.RoleRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Idempotent seeder for the built-in demo accounts (developer / director).
 *
 * <p>Runs once at application startup (after Flyway). It guarantees the seed
 * accounts can always log in, even on an existing database where Flyway V1 may
 * have run with different/older data or where an account got locked:</p>
 * <ul>
 *   <li>creates the user if it does not exist (with a fresh BCrypt hash);</li>
 *   <li>reactivates / unlocks the account and clears failed-login counters;</li>
 *   <li>ensures the correct role is linked.</li>
 * </ul>
 *
 * <p>Existing passwords are preserved unless {@code app.seed.reset-seed-passwords=true}
 * is set (useful to force the documented default passwords back onto a stale DB).</p>
 */
@Component
public class SeedAccountRunner implements CommandLineRunner {

    private final SysUserRepository sysUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean resetPasswords;

    public SeedAccountRunner(SysUserRepository sysUserRepository,
                             RoleRepository roleRepository,
                             PasswordEncoder passwordEncoder,
                             @Value("${app.seed.reset-seed-passwords:false}") boolean resetPasswords) {
        this.sysUserRepository = sysUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.resetPasswords = resetPasswords;
    }

    @Override
    public void run(String... args) {
        ensureSeedUser("developer", "Developer@123",
                "អ្នកគ្រប់គ្រងបច្ចេកទេស", "System Developer",
                "developer@school.com", "012345678", "DEVELOPER");
        ensureSeedUser("director", "Director@123",
                "លោកនាយកសាលា", "School Director",
                "director@school.com", "012987654", "SCHOOL_DIRECTOR");
    }

    private void ensureSeedUser(String username, String password,
                                String fullNameKh, String fullNameEn,
                                String email, String phoneNumber, String roleCode) {
        SysUser user = sysUserRepository.findByUsername(username).orElse(null);

        if (user == null) {
            user = new SysUser();
            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setFullNameKh(fullNameKh);
            user.setFullNameEn(fullNameEn);
            user.setEmail(email);
            user.setPhoneNumber(phoneNumber);
            user.setBranchId(1L);
            user.setIsActive(1);
            user.setIsLocked(0);
            user.setFailedLoginAttempts(0);
            user.setIsDeleted(0);
            user.setCreatedBy("SYSTEM");
            user.setUpdatedBy("SYSTEM");
            user = sysUserRepository.save(user);
        } else {
            boolean changed = false;
            if (user.getIsDeleted() == null || user.getIsDeleted() != 0) {
                user.setIsDeleted(0);
                changed = true;
            }
            if (user.getIsActive() == null || user.getIsActive() != 1) {
                user.setIsActive(1);
                changed = true;
            }
            if (user.getIsLocked() == null || user.getIsLocked() != 0) {
                user.setIsLocked(0);
                user.setLockedAt(null);
                changed = true;
            }
            if (user.getFailedLoginAttempts() == null || user.getFailedLoginAttempts() != 0) {
                user.setFailedLoginAttempts(0);
                changed = true;
            }
            if (resetPasswords && !passwordEncoder.matches(password, user.getPasswordHash())) {
                user.setPasswordHash(passwordEncoder.encode(password));
                changed = true;
            }
            if (changed) {
                user.setUpdatedBy("SYSTEM");
                user.setUpdatedAt(LocalDateTime.now());
                user = sysUserRepository.save(user);
            }
        }

        final SysUser finalUser = user;
        roleRepository.findByCode(roleCode).ifPresent(role -> {
            boolean linked = finalUser.getRoles().stream()
                    .anyMatch(r -> r.getId() != null && r.getId().equals(role.getId()));
            if (!linked) {
                finalUser.getRoles().add(role);
                sysUserRepository.save(finalUser);
            }
        });
    }
}