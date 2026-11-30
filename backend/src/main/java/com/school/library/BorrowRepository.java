package com.school.library;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    List<Borrow> findAllByBranchIdAndIsDeletedOrderByBorrowedAtDesc(Long branchId, Integer isDeleted);

    Optional<Borrow> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<Borrow> findAllByMemberIdAndStatusAndIsDeleted(Long memberId, String status, Integer isDeleted);

    long countByMemberIdAndStatusAndIsDeleted(Long memberId, String status, Integer isDeleted);

    @Query("SELECT b FROM Borrow b WHERE b.branchId = :branchId AND b.status = 'BORROWED' AND b.dueAt < :now AND b.isDeleted = 0 ORDER BY b.dueAt ASC")
    List<Borrow> findOverdueBorrows(@Param("branchId") Long branchId, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(b) FROM Borrow b WHERE b.branchId = :branchId AND b.status = 'BORROWED' AND b.dueAt < :now AND b.isDeleted = 0")
    long countOverdueBorrows(@Param("branchId") Long branchId, @Param("now") LocalDateTime now);

    long countByBranchIdAndStatusAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
