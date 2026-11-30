package com.school.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យបទពិសោធន៍ការងារបុគ្គលិក (Staff Experience Repository)
 */
@Repository
public interface StaffExperienceRepository extends JpaRepository<StaffExperience, Long> {

    Optional<StaffExperience> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<StaffExperience> findAllByStaffIdAndIsDeletedOrderByStartDateDesc(Long staffId, Integer isDeleted);
}
