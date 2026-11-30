package com.school.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកម្រិតវប្បធម៌បុគ្គលិក (Staff Education Repository)
 */
@Repository
public interface StaffEducationRepository extends JpaRepository<StaffEducation, Long> {

    Optional<StaffEducation> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<StaffEducation> findAllByStaffIdAndIsDeletedOrderByGraduatedYearDesc(Long staffId, Integer isDeleted);
}
