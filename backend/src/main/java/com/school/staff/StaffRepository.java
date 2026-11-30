package com.school.staff;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យបុគ្គលិក (Staff Repository)
 */
@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Staff> findBySysUserIdAndIsDeleted(Long sysUserId, Integer isDeleted);

    Optional<Staff> findByCodeAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIdNotAndIsDeleted(String code, Long id, Integer isDeleted);

    boolean existsByPhoneAndIsDeleted(String phone, Integer isDeleted);

    boolean existsByPhoneAndIdNotAndIsDeleted(String phone, Long id, Integer isDeleted);

    long countByIsDeletedAndStatus(Integer isDeleted, String status);

    long countByIsDeleted(Integer isDeleted);

    List<Staff> findAllByPositionIgnoreCaseAndIsDeletedAndStatus(String position, Integer isDeleted, String status);

    List<Staff> findAllByBranchIdAndStatusAndIsDeletedOrderByCodeAsc(Long branchId, String status, Integer isDeleted);

    @Query("SELECT MAX(s.code) FROM Staff s WHERE s.code LIKE CONCAT('STF-', :yearPrefix, '-%')")
    String findMaxCodeForYearPrefix(@Param("yearPrefix") String yearPrefix);

    @Query("""
        SELECT s FROM Staff s
        WHERE s.isDeleted = 0
        AND (:position IS NULL OR :position = '' OR s.position = :position)
        AND (:department IS NULL OR :department = '' OR s.department = :department)
        AND (:branchId IS NULL OR s.branchId = :branchId)
        AND (:status IS NULL OR :status = '' OR s.status = :status)
        AND (:keyword IS NULL OR :keyword = ''
             OR LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
    """)
    Page<Staff> searchStaff(
            @Param("keyword") String keyword,
            @Param("position") String position,
            @Param("department") String department,
            @Param("branchId") Long branchId,
            @Param("status") String status,
            Pageable pageable
    );

    @Query("""
        SELECT s FROM Staff s
        WHERE s.isDeleted = 0
        AND (:position IS NULL OR :position = '' OR s.position = :position)
        AND (:department IS NULL OR :department = '' OR s.department = :department)
        AND (:branchId IS NULL OR s.branchId = :branchId)
        AND (:status IS NULL OR :status = '' OR s.status = :status)
        AND (:keyword IS NULL OR :keyword = ''
             OR LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
        ORDER BY s.id ASC
    """)
    List<Staff> findStaffForExport(
            @Param("keyword") String keyword,
            @Param("position") String position,
            @Param("department") String department,
            @Param("branchId") Long branchId,
            @Param("status") String status
    );
}
