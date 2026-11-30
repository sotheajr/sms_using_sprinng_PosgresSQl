package com.school.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCategoryRepository extends JpaRepository<ItemCategory, Long> {

    List<ItemCategory> findByBranchIdAndIsDeletedOrderByCodeAsc(Long branchId, Integer isDeleted);

    Optional<ItemCategory> findByCodeAndBranchIdAndIsDeleted(String code, Long branchId, Integer isDeleted);

    boolean existsByCodeAndBranchIdAndIsDeleted(String code, Long branchId, Integer isDeleted);
}
