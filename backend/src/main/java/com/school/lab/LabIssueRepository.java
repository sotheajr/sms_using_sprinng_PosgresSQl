package com.school.lab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabIssueRepository extends JpaRepository<LabIssue, Long> {

    List<LabIssue> findAllByBranchIdAndIsDeletedOrderByReportedAtDesc(Long branchId, Integer isDeleted);

    List<LabIssue> findAllByComputerIdAndIsDeletedOrderByReportedAtDesc(Long computerId, Integer isDeleted);

    Optional<LabIssue> findByIdAndIsDeleted(Long id, Integer isDeleted);

    long countByBranchIdAndStatusNotAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
