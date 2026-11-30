package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Long> {

    List<DiscountRule> findByIsDeletedOrderByCodeAsc(Integer isDeleted);

    List<DiscountRule> findByIsDeletedAndIsActiveOrderByCodeAsc(Integer isDeleted, Integer isActive);

    Optional<DiscountRule> findByCodeAndIsDeleted(String code, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
