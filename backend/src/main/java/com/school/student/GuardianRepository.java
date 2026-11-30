package com.school.student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យអាណាព្យាបាលសិស្ស (Guardian Repository)
 */
@Repository
public interface GuardianRepository extends JpaRepository<Guardian, Long> {

    List<Guardian> findAllByStudentIdAndIsDeleted(Long studentId, Integer isDeleted);

    Optional<Guardian> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Guardian> findFirstByStudentIdAndIsPrimaryAndIsDeleted(Long studentId, Integer isPrimary, Integer isDeleted);

    void deleteAllByStudentId(Long studentId);
}
