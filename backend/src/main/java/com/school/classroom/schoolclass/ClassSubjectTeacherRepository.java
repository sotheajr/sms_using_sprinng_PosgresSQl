package com.school.classroom.schoolclass;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (ClassSubjectTeacher Repository)
 */
@Repository
public interface ClassSubjectTeacherRepository extends JpaRepository<ClassSubjectTeacher, Long> {

    List<ClassSubjectTeacher> findAllBySchoolClassIdAndIsDeleted(Long classId, Integer isDeleted);

    List<ClassSubjectTeacher> findAllByTeacherIdAndIsDeleted(Long teacherId, Integer isDeleted);

    Optional<ClassSubjectTeacher> findBySchoolClassIdAndSubjectIdAndIsDeleted(Long classId, Long subjectId, Integer isDeleted);

    boolean existsByTeacherIdAndIsDeleted(Long teacherId, Integer isDeleted);

    boolean existsBySchoolClassIdAndTeacherIdAndIsDeleted(Long classId, Long teacherId, Integer isDeleted);

    boolean existsBySubjectIdAndIsDeleted(Long subjectId, Integer isDeleted);

    @Modifying
    @Query("DELETE FROM ClassSubjectTeacher cst WHERE cst.schoolClass.id = :classId")
    void deleteBySchoolClassId(@Param("classId") Long classId);
}
