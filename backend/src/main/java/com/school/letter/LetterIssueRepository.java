package com.school.letter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LetterIssueRepository extends JpaRepository<LetterIssue, Long> {

    List<LetterIssue> findAllByBranchIdAndIsDeletedOrderByIssuedDateDescCreatedAtDesc(Long branchId, Integer isDeleted);

    Optional<LetterIssue> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<LetterIssue> findByLetterNoAndBranchIdAndIsDeleted(String letterNo, Long branchId, Integer isDeleted);

    List<LetterIssue> findAllByStudentIdAndIsDeletedOrderByIssuedDateDesc(Long studentId, Integer isDeleted);

    List<LetterIssue> findAllByStaffIdAndIsDeletedOrderByIssuedDateDesc(Long staffId, Integer isDeleted);

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);

    @Query(value = "SELECT seq_letter_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextLetterNoSeq();
}
