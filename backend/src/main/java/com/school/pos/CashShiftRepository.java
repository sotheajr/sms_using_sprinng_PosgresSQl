package com.school.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CashShiftRepository extends JpaRepository<CashShift, Long> {

    @Query("SELECT s FROM CashShift s WHERE s.cashier.id = :cashierId AND s.shiftStatus = 'OPEN' AND s.isDeleted = 0 ORDER BY s.openedAt DESC")
    Optional<CashShift> findCurrentOpenShiftByCashier(@Param("cashierId") Long cashierId);

    @Query("SELECT s FROM CashShift s WHERE s.branchId = :branchId AND s.shiftStatus = 'OPEN' AND s.isDeleted = 0 ORDER BY s.openedAt DESC")
    List<CashShift> findAllOpenShifts(@Param("branchId") Long branchId);

    List<CashShift> findByBranchIdAndIsDeletedOrderByOpenedAtDesc(Long branchId, Integer isDeleted);
}
