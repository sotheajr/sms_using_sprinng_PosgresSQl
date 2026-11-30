package com.school.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យឯកសារភ្ជាប់បុគ្គលិក (Staff Document Repository)
 */
@Repository
public interface StaffDocumentRepository extends JpaRepository<StaffDocument, Long> {

    Optional<StaffDocument> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<StaffDocument> findAllByStaffIdAndIsDeletedOrderByIdDesc(Long staffId, Integer isDeleted);
}
