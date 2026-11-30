package com.school.institution.academicyear;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យឆមាសសិក្សា (Term Repository)
 */
@Repository
public interface TermRepository extends JpaRepository<Term, Long> {

    Optional<Term> findByIdAndIsDeleted(Long id, Integer isDeleted);

    List<Term> findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(Long academicYearId, Integer isDeleted);

    long countByAcademicYearIdAndIsDeleted(Long academicYearId, Integer isDeleted);
}
