package com.school.lab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabUsageLogRepository extends JpaRepository<LabUsageLog, Long> {

    List<LabUsageLog> findAllByBranchIdAndIsDeletedOrderByStartedAtDesc(Long branchId, Integer isDeleted);

    List<LabUsageLog> findAllByRoomIdAndIsDeletedOrderByStartedAtDesc(Long roomId, Integer isDeleted);

    List<LabUsageLog> findAllByComputerIdAndIsDeletedOrderByStartedAtDesc(Long computerId, Integer isDeleted);

    Optional<LabUsageLog> findByIdAndIsDeleted(Long id, Integer isDeleted);
}
