package com.school.calendar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolEventRepository extends JpaRepository<SchoolEvent, Long> {

    List<SchoolEvent> findAllByBranchIdAndIsDeletedOrderByStartDateAsc(Long branchId, Integer isDeleted);

    Optional<SchoolEvent> findByIdAndIsDeleted(Long id, Integer isDeleted);

    @Query("SELECT e FROM SchoolEvent e WHERE e.isDeleted = 0 AND e.isActive = 1 " +
           "AND e.startDate <= :endDate AND e.endDate >= :startDate " +
           "ORDER BY e.startDate ASC")
    List<SchoolEvent> findEventsBetweenDates(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT e FROM SchoolEvent e WHERE e.isDeleted = 0 AND e.isActive = 1 " +
           "AND e.type = 'HOLIDAY' " +
           "AND e.startDate <= :endDate AND e.endDate >= :startDate " +
           "ORDER BY e.startDate ASC")
    List<SchoolEvent> findHolidaysBetweenDates(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);

    long countByBranchIdAndTypeAndIsDeleted(Long branchId, String type, Integer isDeleted);
}
