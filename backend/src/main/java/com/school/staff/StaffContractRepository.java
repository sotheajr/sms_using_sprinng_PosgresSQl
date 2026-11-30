package com.school.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកិច្ចសន្យាការងារបុគ្គលិក (Staff Contract Repository)
 */
@Repository
public interface StaffContractRepository extends JpaRepository<StaffContract, Long> {

    Optional<StaffContract> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<StaffContract> findAllByStaffIdAndIsDeletedOrderByStartDateDesc(Long staffId, Integer isDeleted);

    Optional<StaffContract> findFirstByStaffIdAndIsDeletedAndStatusOrderByStartDateDesc(Long staffId, Integer isDeleted, String status);
}
