package com.school.staff.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffAttendanceRepository extends JpaRepository<StaffAttendance, Long> {

    Optional<StaffAttendance> findByStaffIdAndAttendanceDateAndIsDeleted(Long staffId, LocalDate attendanceDate, Integer isDeleted);

    List<StaffAttendance> findAllByBranchIdAndAttendanceDateAndIsDeleted(Long branchId, LocalDate attendanceDate, Integer isDeleted);

    List<StaffAttendance> findAllByAttendanceDateAndIsDeleted(LocalDate attendanceDate, Integer isDeleted);

    List<StaffAttendance> findAllByStaffIdAndAttendanceDateBetweenAndIsDeletedOrderByAttendanceDateAsc(
            Long staffId, LocalDate startDate, LocalDate endDate, Integer isDeleted
    );

    @Query("SELECT a FROM StaffAttendance a WHERE a.isDeleted = 0 " +
           "AND (:branchId IS NULL OR a.branchId = :branchId) " +
           "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "ORDER BY a.attendanceDate ASC, a.staff.nameKm ASC")
    List<StaffAttendance> findMonthlyAttendance(
            @Param("branchId") Long branchId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT COUNT(a) FROM StaffAttendance a WHERE a.isDeleted = 0 " +
           "AND a.attendanceDate = :today " +
           "AND a.status IN ('PRESENT', 'LATE')")
    long countTodayPresentStaff(@Param("today") LocalDate today);

    @Query("SELECT COUNT(a) FROM StaffAttendance a WHERE a.isDeleted = 0 " +
           "AND a.branchId = :branchId " +
           "AND a.attendanceDate = :today " +
           "AND a.status IN ('PRESENT', 'LATE')")
    long countTodayPresentStaffByBranch(@Param("branchId") Long branchId, @Param("today") LocalDate today);
}
