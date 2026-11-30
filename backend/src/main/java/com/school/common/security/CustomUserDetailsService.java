package com.school.common.security;

import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * សេវាកម្មទាញយកព័ត៌មានអ្នកប្រើប្រាស់ពី Database
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserRepository sysUserRepository;

    public CustomUserDetailsService(SysUserRepository sysUserRepository) {
        this.sysUserRepository = sysUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserRepository.findByUsernameAndIsDeleted(username, 0)
            .orElseThrow(() -> new UsernameNotFoundException(
                "រកមិនឃើញអ្នកប្រើប្រាស់ដែលមានឈ្មោះ: " + username + " ឡើយ"
            ));

        return UserPrincipal.create(user);
    }
}
