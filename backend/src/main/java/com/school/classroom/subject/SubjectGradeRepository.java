package com.school.classroom.subject;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកម្រិតថ្នាក់នៃមុខវិជ្ជា (SubjectGrade Repository)
 */
@Repository
public interface SubjectGradeRepository extends JpaRepository<SubjectGrade, Long> {

    List<SubjectGrade> findAllBySubjectIdAndIsDeleted(Long subjectId, Integer isDeleted);

    List<SubjectGrade> findAllByGradeIdAndIsDeleted(Long gradeId, Integer isDeleted);

    Optional<SubjectGrade> findBySubjectIdAndGradeIdAndIsDeleted(Long subjectId, Long gradeId, Integer isDeleted);

    @Modifying
    @Query("DELETE FROM SubjectGrade sg WHERE sg.subject.id = :subjectId")
    void deleteBySubjectId(@Param("subjectId") Long subjectId);
}
