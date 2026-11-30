package com.school.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យម៉ោងសិក្សា (TimeSlot Repository)
 */
@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findAllByIsDeletedOrderByShiftAscSortOrderAsc(Integer isDeleted);

    List<TimeSlot> findAllByShiftAndIsDeletedOrderBySortOrderAsc(String shift, Integer isDeleted);

    List<TimeSlot> findAllByBranchIdAndShiftAndIsDeletedOrderBySortOrderAsc(Long branchId, String shift, Integer isDeleted);

    Optional<TimeSlot> findByIdAndIsDeleted(Long id, Integer isDeleted);

    boolean existsByBranchIdAndShiftAndNameIgnoreCaseAndIsDeleted(Long branchId, String shift, String name, Integer isDeleted);

    boolean existsByBranchIdAndShiftAndNameIgnoreCaseAndIdNotAndIsDeleted(Long branchId, String shift, String name, Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
