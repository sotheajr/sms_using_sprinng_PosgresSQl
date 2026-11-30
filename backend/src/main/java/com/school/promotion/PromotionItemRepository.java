package com.school.promotion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionItemRepository extends JpaRepository<PromotionItem, Long> {

    List<PromotionItem> findAllByBatchIdAndIsDeletedOrderByIdAsc(Long batchId, Integer isDeleted);

    List<PromotionItem> findAllByBatchIdAndFromClassIdAndIsDeletedOrderByIdAsc(Long batchId, Long fromClassId, Integer isDeleted);

    Optional<PromotionItem> findByIdAndIsDeleted(Long id, Integer isDeleted);

    void deleteAllByBatchId(Long batchId);
}
