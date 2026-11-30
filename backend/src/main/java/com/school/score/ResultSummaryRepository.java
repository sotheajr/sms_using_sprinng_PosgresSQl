package com.school.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultSummaryRepository extends JpaRepository<ResultSummary, Long> {

    List<ResultSummary> findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(Long examId, Long classId, Integer isDeleted);

    Optional<ResultSummary> findByExamIdAndEnrollmentIdAndIsDeleted(Long examId, Long enrollmentId, Integer isDeleted);

    List<ResultSummary> findByEnrollmentIdAndIsDeleted(Long enrollmentId, Integer isDeleted);

    List<ResultSummary> findTop5ByIsDeletedOrderByAverageScoreDesc(Integer isDeleted);

    @Modifying
    @Query("UPDATE ResultSummary r SET r.isDeleted = 1 WHERE r.exam.id = :examId AND r.schoolClass.id = :classId")
    void softDeleteByExamIdAndClassId(@Param("examId") Long examId, @Param("classId") Long classId);
}
