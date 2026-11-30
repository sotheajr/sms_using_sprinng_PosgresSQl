package com.school.letter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LetterTemplateRepository extends JpaRepository<LetterTemplate, Long> {

    List<LetterTemplate> findAllByBranchIdAndIsDeletedOrderByTitleKmAsc(Long branchId, Integer isDeleted);

    List<LetterTemplate> findAllByBranchIdAndIsActiveAndIsDeletedOrderByTitleKmAsc(Long branchId, Integer isActive, Integer isDeleted);

    Optional<LetterTemplate> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<LetterTemplate> findByCodeAndBranchIdAndIsDeleted(String code, Long branchId, Integer isDeleted);
}
