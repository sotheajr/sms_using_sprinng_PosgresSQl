package com.school.student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យការចេញកាតសិស្ស (IdCardIssue Repository)
 */
@Repository
public interface IdCardIssueRepository extends JpaRepository<IdCardIssue, Long> {

    Optional<IdCardIssue> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<IdCardIssue> findFirstByStudentIdAndIsDeletedOrderByIssuedDateDesc(Long studentId, Integer isDeleted);

    boolean existsByCardNoAndIsDeleted(String cardNo, Integer isDeleted);

    @Query("SELECT MAX(c.cardNo) FROM IdCardIssue c WHERE c.cardNo LIKE CONCAT('CARD-', :yearPrefix, '-%')")
    String findMaxCardNoForYearPrefix(@Param("yearPrefix") String yearPrefix);
}
