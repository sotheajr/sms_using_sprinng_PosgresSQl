package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findFirstByIsDeletedOrderByRateDateDesc(Integer isDeleted);

    Optional<ExchangeRate> findByRateDateAndIsDeleted(LocalDate rateDate, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
