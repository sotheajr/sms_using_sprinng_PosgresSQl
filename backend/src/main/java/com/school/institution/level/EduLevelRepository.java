package com.school.institution.level;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកម្រិតសិក្សា (EduLevel Repository)
 */
@Repository
public interface EduLevelRepository extends JpaRepository<EduLevel, Long> {

    Optional<EduLevel> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<EduLevel> findAllByIsDeletedOrderBySortOrderAsc(Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    @Query("""
        SELECT l FROM EduLevel l
        WHERE l.isDeleted = 0
        AND (:keyword IS NULL OR :keyword = ''
             OR LOWER(l.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(l.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
    """)
    Page<EduLevel> searchEduLevels(@Param("keyword") String keyword, Pageable pageable);
}
