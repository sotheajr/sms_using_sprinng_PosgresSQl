package com.school.daycare;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DaycareEnrollmentRepository extends JpaRepository<DaycareEnrollment, Long> {

    List<DaycareEnrollment> findAllByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    List<DaycareEnrollment> findAllByStatusAndIsDeletedOrderByCreatedAtDesc(String status, Integer isDeleted);

    List<DaycareEnrollment> findAllByStudentIdAndIsDeleted(Long studentId, Integer isDeleted);

    Optional<DaycareEnrollment> findFirstByStudentIdAndStatusAndIsDeleted(Long studentId, String status, Integer isDeleted);

    @Query("SELECT d FROM DaycareEnrollment d WHERE d.student.id = :studentId " +
           "AND d.status = 'ACTIVE' AND d.isDeleted = 0 " +
           "AND d.startDate <= :monthEnd " +
           "AND (d.endDate IS NULL OR d.endDate >= :monthStart)")
    Optional<DaycareEnrollment> findActiveForStudentInMonth(
            @Param("studentId") Long studentId,
            @Param("monthStart") LocalDate monthStart,
            @Param("monthEnd") LocalDate monthEnd);

    long countByIsDeleted(Integer isDeleted);

    long countByStatusAndIsDeleted(String status, Integer isDeleted);
}
