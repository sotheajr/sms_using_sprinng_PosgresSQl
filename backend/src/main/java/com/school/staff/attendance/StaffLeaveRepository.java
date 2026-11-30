package com.school.staff.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffLeaveRepository extends JpaRepository<StaffLeave, Long> {

    Optional<StaffLeave> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<StaffLeave> findAllByBranchIdAndIsDeletedOrderByCreatedAtDesc(Long branchId, Integer isDeleted);

    List<StaffLeave> findAllByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    @Query("SELECT l FROM StaffLeave l WHERE l.isDeleted = 0 " +
           "AND (:branchId IS NULL OR l.branchId = :branchId) " +
           "AND (:status IS NULL OR l.status = :status) " +
           "ORDER BY l.createdAt DESC")
    List<StaffLeave> findFilteredLeaves(@Param("branchId") Long branchId, @Param("status") String status);

    @Query("SELECT l FROM StaffLeave l WHERE l.isDeleted = 0 AND l.status = 'APPROVED' " +
           "AND l.staff.id = :staffId " +
           "AND :date BETWEEN l.startDate AND l.endDate")
    Optional<StaffLeave> findApprovedLeaveOnDate(@Param("staffId") Long staffId, @Param("date") LocalDate date);

    @Query("SELECT l FROM StaffLeave l WHERE l.isDeleted = 0 AND l.status = 'APPROVED' " +
           "AND (:branchId IS NULL OR l.branchId = :branchId) " +
           "AND :date BETWEEN l.startDate AND l.endDate")
    List<StaffLeave> findApprovedLeavesOnDate(@Param("branchId") Long branchId, @Param("date") LocalDate date);
}
