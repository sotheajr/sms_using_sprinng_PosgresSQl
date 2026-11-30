package com.school.daycare;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DaycareLogRepository extends JpaRepository<DaycareLog, Long> {

    List<DaycareLog> findAllByLogDateAndIsDeleted(LocalDate logDate, Integer isDeleted);

    List<DaycareLog> findAllByStudentIdAndIsDeletedOrderByLogDateDesc(Long studentId, Integer isDeleted);

    Optional<DaycareLog> findFirstByStudentIdAndLogDateAndIsDeleted(Long studentId, LocalDate logDate, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
