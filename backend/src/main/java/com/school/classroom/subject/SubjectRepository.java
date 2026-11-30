package com.school.classroom.subject;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យមុខវិជ្ជា (Subject Repository)
 */
@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Subject> findByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIdNotAndIsDeleted(String code, Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    List<Subject> findAllByIsDeletedOrderByCodeAsc(Integer isDeleted);

    @Query("""
        SELECT s FROM Subject s
        WHERE s.isDeleted = 0
        AND (:keyword IS NULL OR :keyword = ''
             OR LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
        ORDER BY s.code ASC
    """)
    Page<Subject> searchSubjects(@Param("keyword") String keyword, Pageable pageable);
}
