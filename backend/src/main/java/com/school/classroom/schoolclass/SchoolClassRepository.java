package com.school.classroom.schoolclass;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យថ្នាក់រៀន (SchoolClass Repository)
 */
@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {

    Optional<SchoolClass> findByIdAndIsDeleted(Long id, Integer isDeleted);

    boolean existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIsDeleted(
            Long branchId, Long academicYearId, Long gradeId, String name, Integer isDeleted
    );

    boolean existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIdNotAndIsDeleted(
            Long branchId, Long academicYearId, Long gradeId, String name, Long id, Integer isDeleted
    );

    boolean existsByAcademicYearIdAndRoomIdAndShiftAndIsDeleted(
            Long academicYearId, Long roomId, String shift, Integer isDeleted
    );

    boolean existsByAcademicYearIdAndRoomIdAndShiftAndIdNotAndIsDeleted(
            Long academicYearId, Long roomId, String shift, Long id, Integer isDeleted
    );

    boolean existsByRoomIdAndIsDeleted(Long roomId, Integer isDeleted);

    boolean existsByGradeIdAndIsDeleted(Long gradeId, Integer isDeleted);

    boolean existsByHomeroomTeacherIdAndIsDeleted(Long teacherId, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    long countByAcademicYearIdAndIsDeleted(Long academicYearId, Integer isDeleted);

    long countByBranchIdAndAcademicYearIdAndIsDeleted(Long branchId, Long academicYearId, Integer isDeleted);

    List<SchoolClass> findAllByHomeroomTeacherIdAndIsDeleted(Long teacherId, Integer isDeleted);

    List<SchoolClass> findAllByAcademicYearIdAndIsDeleted(Long academicYearId, Integer isDeleted);

    List<SchoolClass> findAllByAcademicYearIdAndIsDeletedOrderByNameAsc(Long academicYearId, Integer isDeleted);

    @Query("""
        SELECT c FROM SchoolClass c
        WHERE c.isDeleted = 0
        AND (:academicYearId IS NULL OR c.academicYear.id = :academicYearId)
        AND (:gradeId IS NULL OR c.grade.id = :gradeId)
        AND (:branchId IS NULL OR c.branchId = :branchId)
        AND (:shift IS NULL OR :shift = '' OR c.shift = :shift)
        AND (:keyword IS NULL OR :keyword = '' OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY c.grade.sortOrder ASC, c.name ASC
    """)
    Page<SchoolClass> searchClasses(
            @Param("keyword") String keyword,
            @Param("academicYearId") Long academicYearId,
            @Param("gradeId") Long gradeId,
            @Param("branchId") Long branchId,
            @Param("shift") String shift,
            Pageable pageable
    );
}
