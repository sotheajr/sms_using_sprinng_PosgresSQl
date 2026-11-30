package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Optional<Expense> findByExpenseNoAndIsDeleted(String expenseNo, Integer isDeleted);

    List<Expense> findByBranchIdAndIsDeletedOrderByExpenseDateDesc(Long branchId, Integer isDeleted);

    @Query("SELECT e FROM Expense e WHERE e.branchId = :branchId AND e.isDeleted = 0 AND e.expenseDate >= :start AND e.expenseDate <= :end ORDER BY e.expenseDate ASC")
    List<Expense> findExpensesBetween(@Param("branchId") Long branchId,
                                     @Param("start") LocalDate start,
                                     @Param("end") LocalDate end);

    @Query(value = "SELECT seq_expense_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextExpenseSeq();

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.branchId = :branchId AND e.isDeleted = 0 AND e.expenseDate >= :monthStart AND e.expenseDate <= :monthEnd")
    long countMonthExpenses(@Param("branchId") Long branchId,
                            @Param("monthStart") LocalDate monthStart,
                            @Param("monthEnd") LocalDate monthEnd);
}
