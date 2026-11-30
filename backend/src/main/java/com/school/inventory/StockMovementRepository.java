package com.school.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByBranchIdAndIsDeletedOrderByMovedAtDesc(Long branchId, Integer isDeleted);

    List<StockMovement> findByItemIdAndIsDeletedOrderByMovedAtDesc(Long itemId, Integer isDeleted);

    @Query(value = "SELECT seq_stock_ref_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextStockRefSeq();
}
