package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeeItemRepository extends JpaRepository<FeeItem, Long> {

    List<FeeItem> findByIsDeletedOrderByCodeAsc(Integer isDeleted);

    List<FeeItem> findByIsDeletedAndIsActiveOrderByCodeAsc(Integer isDeleted, Integer isActive);

    Optional<FeeItem> findByCodeAndIsDeleted(String code, Integer isDeleted);

    @Query("SELECT f FROM FeeItem f WHERE f.isDeleted = 0 AND f.isActive = 1 AND (f.grade.id = :gradeId OR f.grade IS NULL) ORDER BY f.code ASC")
    List<FeeItem> findApplicableFeesForGrade(@Param("gradeId") Long gradeId);

    long countByIsDeleted(Integer isDeleted);

    long countByIsDeletedAndIsActive(Integer isDeleted, Integer isActive);
}
