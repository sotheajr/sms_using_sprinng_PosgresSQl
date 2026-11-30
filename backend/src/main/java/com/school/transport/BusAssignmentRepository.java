package com.school.transport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusAssignmentRepository extends JpaRepository<BusAssignment, Long> {

    List<BusAssignment> findAllByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    List<BusAssignment> findAllByRouteIdAndStatusAndIsDeleted(Long routeId, String status, Integer isDeleted);

    List<BusAssignment> findAllByStudentIdAndIsDeleted(Long studentId, Integer isDeleted);

    Optional<BusAssignment> findFirstByStudentIdAndStatusAndIsDeleted(Long studentId, String status, Integer isDeleted);

    long countByRouteIdAndStatusAndIsDeleted(Long routeId, String status, Integer isDeleted);

    @Query("SELECT b FROM BusAssignment b WHERE b.student.id = :studentId " +
           "AND b.status = 'ACTIVE' AND b.isDeleted = 0 " +
           "AND b.startDate <= :monthEnd " +
           "AND (b.endDate IS NULL OR b.endDate >= :monthStart)")
    Optional<BusAssignment> findActiveForStudentInMonth(
            @Param("studentId") Long studentId,
            @Param("monthStart") LocalDate monthStart,
            @Param("monthEnd") LocalDate monthEnd);

    long countByIsDeleted(Integer isDeleted);
}
