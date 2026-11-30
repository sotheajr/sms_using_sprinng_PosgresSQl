package com.school.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកាលវិភាគបង្រៀន & រៀន (TimetableEntry Repository)
 */
@Repository
public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {

    List<TimetableEntry> findAllBySchoolClassIdAndIsDeleted(Long classId, Integer isDeleted);

    List<TimetableEntry> findAllByTeacherIdAndIsDeleted(Long teacherId, Integer isDeleted);

    List<TimetableEntry> findAllByTeacherIdAndDayOfWeekAndIsDeleted(Long teacherId, String dayOfWeek, Integer isDeleted);

    List<TimetableEntry> findAllByRoomIdAndIsDeleted(Long roomId, Integer isDeleted);

    @Query("SELECT te FROM TimetableEntry te WHERE te.teacher.id = :teacherId AND te.schoolClass.academicYear.id = :academicYearId AND te.isDeleted = :isDeleted")
    List<TimetableEntry> findAllByTeacherIdAndAcademicYearIdAndIsDeleted(
            @Param("teacherId") Long teacherId,
            @Param("academicYearId") Long academicYearId,
            @Param("isDeleted") Integer isDeleted
    );

    @Query("SELECT te FROM TimetableEntry te WHERE te.room.id = :roomId AND te.schoolClass.academicYear.id = :academicYearId AND te.isDeleted = :isDeleted")
    List<TimetableEntry> findAllByRoomIdAndAcademicYearIdAndIsDeleted(
            @Param("roomId") Long roomId,
            @Param("academicYearId") Long academicYearId,
            @Param("isDeleted") Integer isDeleted
    );

    Optional<TimetableEntry> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<TimetableEntry> findFirstBySchoolClassIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
            Long classId, String dayOfWeek, Long timeSlotId, Integer isDeleted
    );

    Optional<TimetableEntry> findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
            Long teacherId, String dayOfWeek, Long timeSlotId, Integer isDeleted
    );

    Optional<TimetableEntry> findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
            Long roomId, String dayOfWeek, Long timeSlotId, Integer isDeleted
    );

    long countBySchoolClassIdAndSubjectIdAndIsDeleted(Long classId, Long subjectId, Integer isDeleted);

    boolean existsBySchoolClassIdAndTeacherIdAndIsDeleted(Long classId, Long teacherId, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
