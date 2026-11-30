package com.school.institution.branch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យសាខាសាលារៀន (Branch Repository)
 */
@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    Optional<Branch> findByIdAndIsDeleted(Long id, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIdNotAndIsDeleted(String code, Long id, Integer isDeleted);

    long countByIsDeletedAndIsActive(Integer isDeleted, Integer isActive);

    long countByIsDeleted(Integer isDeleted);

    @Query("""
        SELECT b FROM Branch b
        WHERE b.isDeleted = 0
        AND (:isActive IS NULL OR b.isActive = :isActive)
        AND (:keyword IS NULL OR :keyword = ''
             OR LOWER(b.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(b.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(b.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(b.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
    """)
    Page<Branch> searchBranches(
            @Param("keyword") String keyword,
            @Param("isActive") Integer isActive,
            Pageable pageable
    );
}
