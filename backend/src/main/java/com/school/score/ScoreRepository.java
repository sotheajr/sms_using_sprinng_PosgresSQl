package com.school.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {

    Optional<Score> findByExamIdAndEnrollmentIdAndSubjectIdAndIsDeleted(
            Long examId, Long enrollmentId, Long subjectId, Integer isDeleted);

    List<Score> findByExamIdAndEnrollmentIdAndIsDeleted(Long examId, Long enrollmentId, Integer isDeleted);

    @Query("SELECT s FROM Score s WHERE s.exam.id = :examId AND s.enrollment.schoolClass.id = :classId AND s.isDeleted = 0")
    List<Score> findByExamIdAndClassId(@Param("examId") Long examId, @Param("classId") Long classId);

    @Query("SELECT s FROM Score s WHERE s.exam.id = :examId AND s.subject.id = :subjectId AND s.enrollment.schoolClass.id = :classId AND s.isDeleted = 0")
    List<Score> findByExamIdAndSubjectIdAndClassId(
            @Param("examId") Long examId, @Param("subjectId") Long subjectId, @Param("classId") Long classId);
}
