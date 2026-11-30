package com.school.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យសៀវភៅតាមដានការសិក្សា (Study Tracking Repository)
 */
@Repository
public interface StudyTrackingRepository extends JpaRepository<StudyTracking, Long> {

    Optional<StudyTracking> findByEnrollmentIdAndTrackingMonthAndIsDeleted(Long enrollmentId, String trackingMonth, Integer isDeleted);

    List<StudyTracking> findByEnrollmentIdAndIsDeletedOrderByTrackingMonthDesc(Long enrollmentId, Integer isDeleted);

    @Query("""
        SELECT st FROM StudyTracking st
        WHERE st.isDeleted = 0
          AND st.enrollment.schoolClass.id = :classId
          AND st.trackingMonth = :trackingMonth
    """)
    List<StudyTracking> findByClassIdAndTrackingMonth(
            @Param("classId") Long classId,
            @Param("trackingMonth") String trackingMonth
    );

    long countByTrackingMonthAndIsDeleted(String trackingMonth, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
