package com.school.promotion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionBatchRepository extends JpaRepository<PromotionBatch, Long> {

    List<PromotionBatch> findAllByBranchIdAndIsDeletedOrderByIdDesc(Long branchId, Integer isDeleted);

    Optional<PromotionBatch> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<PromotionBatch> findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(
            Long fromYearId, Long toYearId, String status, Integer isDeleted
    );

    long countByBranchIdAndStatusAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
