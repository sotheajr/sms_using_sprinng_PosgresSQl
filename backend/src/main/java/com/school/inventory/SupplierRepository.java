package com.school.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findByBranchIdAndIsDeletedOrderByNameKmAsc(Long branchId, Integer isDeleted);

    Optional<Supplier> findByCodeAndBranchIdAndIsDeleted(String code, Long branchId, Integer isDeleted);

    boolean existsByCodeAndBranchIdAndIsDeleted(String code, Long branchId, Integer isDeleted);
}
