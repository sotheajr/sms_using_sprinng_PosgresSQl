package com.school.institution.academicyear;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យឆ្នាំសិក្សា (Academic Year Repository)
 */
@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {

    Optional<AcademicYear> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<AcademicYear> findFirstByIsCurrentAndIsDeleted(Integer isCurrent, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    @Modifying
    @Query("UPDATE AcademicYear y SET y.isCurrent = 0, y.updatedAt = CURRENT_TIMESTAMP WHERE y.isCurrent = 1 AND y.isDeleted = 0")
    void clearCurrentAcademicYear();

    @Query("""
        SELECT y FROM AcademicYear y
        WHERE y.isDeleted = 0
        AND (:keyword IS NULL OR :keyword = '' OR LOWER(y.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<AcademicYear> searchAcademicYears(@Param("keyword") String keyword, Pageable pageable);
}
