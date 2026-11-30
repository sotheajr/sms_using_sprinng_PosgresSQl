package com.school.institution.level;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យថ្នាក់រៀន (Grade Repository)
 */
@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    Optional<Grade> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<Grade> findAllByEduLevelIdAndIsDeletedOrderBySortOrderAsc(Long eduLevelId, Integer isDeleted);

    List<Grade> findAllByIsDeletedOrderBySortOrderAsc(Integer isDeleted);

    long countByEduLevelIdAndIsDeleted(Long eduLevelId, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    boolean existsByNextGradeIdAndIsDeleted(Long nextGradeId, Integer isDeleted);
}
