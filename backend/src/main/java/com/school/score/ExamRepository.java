package com.school.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByIsDeletedOrderByIdDesc(Integer isDeleted);

    List<Exam> findByAcademicYearIdAndIsDeletedOrderByIdDesc(Long academicYearId, Integer isDeleted);

    List<Exam> findByExamMonthAndIsDeleted(Integer examMonth, Integer isDeleted);

    Optional<Exam> findFirstByAcademicYearIdAndExamMonthAndIsDeleted(Long academicYearId, Integer examMonth, Integer isDeleted);

    Optional<Exam> findByIdAndIsDeleted(Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
