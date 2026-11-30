package com.school.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យវត្តមានសិស្ស (Attendance Repository)
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEnrollmentIdAndAttendanceDateAndIsDeleted(Long enrollmentId, LocalDate date, Integer isDeleted);

    Optional<Attendance> findFirstByEnrollmentIdAndAttendanceDateAndIsDeleted(Long enrollmentId, LocalDate date, Integer isDeleted);

    List<Attendance> findAllByAttendanceDateAndIsDeleted(LocalDate date, Integer isDeleted);

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.isDeleted = 0
          AND a.enrollment.schoolClass.id = :classId
          AND a.attendanceDate = :date
    """)
    List<Attendance> findAllByClassIdAndDate(@Param("classId") Long classId, @Param("date") LocalDate date);

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.isDeleted = 0
          AND a.enrollment.schoolClass.id = :classId
          AND a.attendanceDate BETWEEN :startDate AND :endDate
        ORDER BY a.attendanceDate ASC
    """)
    List<Attendance> findAllByClassIdAndDateRange(
            @Param("classId") Long classId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.isDeleted = 0
          AND a.enrollment.id = :enrollmentId
          AND a.attendanceDate BETWEEN :startDate AND :endDate
        ORDER BY a.attendanceDate ASC
    """)
    List<Attendance> findAllByEnrollmentIdAndDateRange(
            @Param("enrollmentId") Long enrollmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.isDeleted = 0
          AND a.status IN :statuses
          AND (:classId IS NULL OR a.enrollment.schoolClass.id = :classId)
          AND a.attendanceDate BETWEEN :startDate AND :endDate
        ORDER BY a.attendanceDate DESC, a.enrollment.student.nameKm ASC
    """)
    List<Attendance> findAbsentRecords(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("classId") Long classId,
            @Param("statuses") Collection<String> statuses
    );

    long countByAttendanceDateAndIsDeleted(LocalDate date, Integer isDeleted);

    long countByAttendanceDateAndStatusAndIsDeleted(LocalDate date, String status, Integer isDeleted);

    long countByAttendanceDateAndStatusInAndIsDeleted(LocalDate date, Collection<String> statuses, Integer isDeleted);

    long countByEnrollmentIdAndStatusAndIsDeleted(Long enrollmentId, String status, Integer isDeleted);
}
