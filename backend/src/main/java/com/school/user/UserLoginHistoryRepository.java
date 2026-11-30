package com.school.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository សម្រាប់គ្រប់គ្រងប្រវត្តិចូលប្រើប្រាស់ប្រព័ន្ធ (UserLoginHistory)
 */
@Repository
public interface UserLoginHistoryRepository extends JpaRepository<UserLoginHistory, Long> {

    List<UserLoginHistory> findTop20ByUserIdOrderByLoginTimeDesc(Long userId);

    Page<UserLoginHistory> findByUserIdOrderByLoginTimeDesc(Long userId, Pageable pageable);

    Page<UserLoginHistory> findByUsernameOrderByLoginTimeDesc(String username, Pageable pageable);
}
