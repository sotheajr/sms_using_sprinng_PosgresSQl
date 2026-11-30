package com.school.lab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComputerRepository extends JpaRepository<Computer, Long> {

    List<Computer> findAllByBranchIdAndIsDeletedOrderByCodeAsc(Long branchId, Integer isDeleted);

    List<Computer> findAllByRoomIdAndIsDeletedOrderByCodeAsc(Long roomId, Integer isDeleted);

    Optional<Computer> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Computer> findByCodeAndRoomIdAndIsDeleted(String code, Long roomId, Integer isDeleted);

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);

    long countByBranchIdAndStatusAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
