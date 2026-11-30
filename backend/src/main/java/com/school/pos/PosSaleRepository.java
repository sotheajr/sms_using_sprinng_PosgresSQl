package com.school.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PosSaleRepository extends JpaRepository<PosSale, Long> {

    Optional<PosSale> findBySaleNoAndIsDeleted(String saleNo, Integer isDeleted);

    List<PosSale> findByBranchIdAndIsDeletedOrderByCreatedAtDesc(Long branchId, Integer isDeleted);

    @Query("SELECT s FROM PosSale s WHERE s.shift.id = :shiftId AND s.isDeleted = 0 ORDER BY s.createdAt DESC")
    List<PosSale> findByShiftId(@Param("shiftId") Long shiftId);

    @Query("SELECT s FROM PosSale s WHERE s.branchId = :branchId AND s.isDeleted = 0 AND s.createdAt >= :start AND s.createdAt <= :end ORDER BY s.createdAt DESC")
    List<PosSale> findByBranchIdAndDateRange(@Param("branchId") Long branchId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    @Query("SELECT s FROM PosSale s WHERE s.branchId = :branchId AND s.isDeleted = 0 AND s.saleStatus = 'COMPLETED' AND s.createdAt >= :start AND s.createdAt <= :end ORDER BY s.createdAt ASC")
    List<PosSale> findCompletedSalesBetween(@Param("branchId") Long branchId,
                                           @Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end);

    @Query(value = "SELECT seq_pos_sale_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextSaleSeq();

    @Query("SELECT COUNT(s) FROM PosSale s WHERE s.branchId = :branchId AND s.isDeleted = 0 AND s.createdAt >= :todayStart")
    long countTodaySales(@Param("branchId") Long branchId, @Param("todayStart") LocalDateTime todayStart);
}
