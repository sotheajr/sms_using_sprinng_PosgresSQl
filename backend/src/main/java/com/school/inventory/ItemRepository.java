package com.school.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByBranchIdAndIsDeletedOrderByNameKmAsc(Long branchId, Integer isDeleted);

    Optional<Item> findBySkuAndBranchIdAndIsDeleted(String sku, Long branchId, Integer isDeleted);

    Optional<Item> findByBarcodeAndBranchIdAndIsDeleted(String barcode, Long branchId, Integer isDeleted);

    boolean existsBySkuAndBranchIdAndIsDeleted(String sku, Long branchId, Integer isDeleted);

    @Query("SELECT i FROM Item i WHERE i.branchId = :branchId AND i.isDeleted = 0 AND i.stockQty <= i.minQty ORDER BY i.stockQty ASC")
    List<Item> findLowStockItems(@Param("branchId") Long branchId);

    @Query("SELECT COUNT(i) FROM Item i WHERE i.branchId = :branchId AND i.isDeleted = 0 AND i.stockQty <= i.minQty")
    long countLowStockItems(@Param("branchId") Long branchId);

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);
}
