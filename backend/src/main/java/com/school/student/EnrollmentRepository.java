package com.school.student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យការចុះឈ្មោះចូលរៀន (Enrollment Repository)
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findAllByStudentIdAndIsDeletedOrderByEnrolledDateDesc(Long studentId, Integer isDeleted);

    List<Enrollment> findAllBySchoolClassIdAndStatusAndIsDeleted(Long classId, String status, Integer isDeleted);

    List<Enrollment> findAllByAcademicYearIdAndStatusAndIsDeleted(Long academicYearId, String status, Integer isDeleted);

    Optional<Enrollment> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Enrollment> findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(
            Long studentId, String status, Integer isDeleted
    );

    Optional<Enrollment> findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(
            Long studentId, Long academicYearId, String status, Integer isDeleted
    );

    boolean existsByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(
            Long studentId, Long academicYearId, String status, Integer isDeleted
    );

    long countBySchoolClassIdAndStatusAndIsDeleted(Long classId, String status, Integer isDeleted);

    long countByStatusAndIsDeleted(String status, Integer isDeleted);

    long countByAcademicYearIdAndStatusAndIsDeleted(Long academicYearId, String status, Integer isDeleted);

    long countByBranchIdAndAcademicYearIdAndStatusAndIsDeleted(Long branchId, Long academicYearId, String status, Integer isDeleted);
}
