package com.school.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HonorRollRepository extends JpaRepository<HonorRoll, Long> {

    List<HonorRoll> findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(Long examId, Long classId, Integer isDeleted);

    List<HonorRoll> findByExamIdAndIsDeletedOrderByRankPositionAsc(Long examId, Integer isDeleted);

    List<HonorRoll> findByAcademicYearIdAndHonorTypeAndIsDeletedOrderByRankPositionAsc(Long academicYearId, String honorType, Integer isDeleted);

    @Modifying
    @Query("UPDATE HonorRoll h SET h.isDeleted = 1 WHERE h.exam.id = :examId AND h.schoolClass.id = :classId")
    void softDeleteByExamIdAndClassId(@Param("examId") Long examId, @Param("classId") Long classId);
}
