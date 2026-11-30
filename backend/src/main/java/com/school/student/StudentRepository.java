package com.school.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យសិស្សានុសិស្ស (Student Repository)
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Student> findByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    boolean existsByCodeIgnoreCaseAndIsDeleted(String code, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    @Query("SELECT MAX(s.code) FROM Student s WHERE s.code LIKE CONCAT('STU-', :yearPrefix, '-%')")
    String findMaxCodeForYearPrefix(@Param("yearPrefix") String yearPrefix);

    @Query("""
        SELECT DISTINCT s FROM Student s
        LEFT JOIN s.enrollments e
        WHERE s.isDeleted = 0
          AND (:keyword IS NULL OR LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(s.nameKm) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(s.nameEn) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:status IS NULL OR s.status = :status)
          AND (:branchId IS NULL OR s.branchId = :branchId)
          AND (:classId IS NULL OR (e.isDeleted = 0 AND e.status = 'ACTIVE' AND e.schoolClass.id = :classId))
          AND (:gradeId IS NULL OR (e.isDeleted = 0 AND e.status = 'ACTIVE' AND e.schoolClass.grade.id = :gradeId))
    """)
    Page<Student> searchStudents(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("branchId") Long branchId,
            @Param("classId") Long classId,
            @Param("gradeId") Long gradeId,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT s FROM Student s
        JOIN s.enrollments e
        WHERE s.isDeleted = 0
          AND e.isDeleted = 0
          AND e.status = 'ACTIVE'
          AND e.schoolClass.id = :classId
        ORDER BY s.nameKm ASC
    """)
    List<Student> findAllActiveInClass(@Param("classId") Long classId);
}
