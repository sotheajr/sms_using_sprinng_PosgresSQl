package com.school.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository សម្រាប់គ្រប់គ្រងទិន្នន័យអ្នកប្រើប្រាស់ (SysUser)
 */
@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long> {

    Optional<SysUser> findByUsernameAndIsDeleted(String username, Integer isDeleted);

    Optional<SysUser> findByUsername(String username);

    boolean existsByUsernameAndIsDeleted(String username, Integer isDeleted);

    @Query("""
        SELECT DISTINCT u FROM SysUser u
        LEFT JOIN u.roles r
        WHERE u.isDeleted = 0
          AND (:search IS NULL OR :search = '' OR
               LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(u.fullNameKh) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(u.fullNameEn) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(u.phoneNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:roleCode IS NULL OR :roleCode = '' OR r.code = :roleCode)
          AND (:isActive IS NULL OR u.isActive = :isActive)
    """)
    Page<SysUser> searchUsers(
        @Param("search") String search,
        @Param("roleCode") String roleCode,
        @Param("isActive") Integer isActive,
        Pageable pageable
    );

    long countByIsDeletedAndIsActive(Integer isDeleted, Integer isActive);

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);
}
