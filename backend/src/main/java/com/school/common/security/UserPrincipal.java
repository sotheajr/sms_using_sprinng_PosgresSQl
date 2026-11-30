package com.school.common.security;

import com.school.user.SysUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ថ្នាក់តំណាងឱ្យព័ត៌មានអ្នកប្រើប្រាស់សម្រាប់ Spring Security
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String fullNameKh;
    private final String fullNameEn;
    private final String email;
    private final Long branchId;
    private final boolean active;
    private final boolean locked;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String username, String password, String fullNameKh, String fullNameEn,
                         String email, Long branchId, boolean active, boolean locked,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullNameKh = fullNameKh;
        this.fullNameEn = fullNameEn;
        this.email = email;
        this.branchId = branchId;
        this.active = active;
        this.locked = locked;
        this.authorities = authorities;
    }

    public static UserPrincipal create(SysUser user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getCode()))
            .collect(Collectors.toList());

        return new UserPrincipal(
            user.getId(),
            user.getUsername(),
            user.getPasswordHash(),
            user.getFullNameKh(),
            user.getFullNameEn(),
            user.getEmail(),
            user.getBranchId(),
            user.getIsActive() != null && user.getIsActive() == 1,
            user.getIsLocked() != null && user.getIsLocked() == 1,
            authorities
        );
    }

    public Long getId() {
        return id;
    }

    public String getFullNameKh() {
        return fullNameKh;
    }

    public String getFullNameEn() {
        return fullNameEn;
    }

    public String getEmail() {
        return email;
    }

    public Long getBranchId() {
        return branchId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !locked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
