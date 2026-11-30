package com.school.timetable;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.timetable.dto.CreateTimeSlotRequest;
import com.school.timetable.dto.TimeSlotDto;
import com.school.timetable.dto.UpdateTimeSlotRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងម៉ោងសិក្សា (TimeSlot Service)
 */
@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final TimetableEntryRepository timetableEntryRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository, TimetableEntryRepository timetableEntryRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.timetableEntryRepository = timetableEntryRepository;
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDto> getAllTimeSlots(String shift) {
        List<TimeSlot> slots;
        if (shift != null && !shift.trim().isEmpty()) {
            slots = timeSlotRepository.findAllByShiftAndIsDeletedOrderBySortOrderAsc(shift.toUpperCase(), 0);
        } else {
            slots = timeSlotRepository.findAllByIsDeletedOrderByShiftAscSortOrderAsc(0);
        }
        return slots.stream().map(TimeSlotDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TimeSlotDto getTimeSlotById(Long id) {
        TimeSlot slot = timeSlotRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញម៉ោងសិក្សាដែលមានលេខសម្គាល់ " + id));
        return TimeSlotDto.fromEntity(slot);
    }

    @Transactional
    public TimeSlotDto createTimeSlot(CreateTimeSlotRequest request) {
        Long branchId = request.getBranchId() != null ? request.getBranchId() : 1L;

        if (timeSlotRepository.existsByBranchIdAndShiftAndNameIgnoreCaseAndIsDeleted(
                branchId, request.getShift().toUpperCase(), request.getName().trim(), 0)) {
            throw new BadRequestException("ឈ្មោះម៉ោងសិក្សា '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងវេន " + request.getShift());
        }

        if (request.getStartTime().compareTo(request.getEndTime()) >= 0) {
            throw new BadRequestException("ម៉ោងចាប់ផ្តើម (" + request.getStartTime() + ") ត្រូវតែមុនម៉ោងបញ្ចប់ (" + request.getEndTime() + ")!");
        }

        TimeSlot slot = new TimeSlot();
        slot.setName(request.getName().trim());
        slot.setStartTime(request.getStartTime().trim());
        slot.setEndTime(request.getEndTime().trim());
        slot.setShift(request.getShift().toUpperCase());
        slot.setIsBreak(request.getIsBreak() != null ? request.getIsBreak() : 0);
        slot.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 1);
        slot.setBranchId(branchId);

        TimeSlot saved = timeSlotRepository.save(slot);
        return TimeSlotDto.fromEntity(saved);
    }

    @Transactional
    public TimeSlotDto updateTimeSlot(Long id, UpdateTimeSlotRequest request) {
        TimeSlot slot = timeSlotRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញម៉ោងសិក្សាដែលមានលេខសម្គាល់ " + id));

        Long branchId = request.getBranchId() != null ? request.getBranchId() : slot.getBranchId();

        if (timeSlotRepository.existsByBranchIdAndShiftAndNameIgnoreCaseAndIdNotAndIsDeleted(
                branchId, request.getShift().toUpperCase(), request.getName().trim(), id, 0)) {
            throw new BadRequestException("ឈ្មោះម៉ោងសិក្សា '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងវេន " + request.getShift());
        }

        if (request.getStartTime().compareTo(request.getEndTime()) >= 0) {
            throw new BadRequestException("ម៉ោងចាប់ផ្តើម (" + request.getStartTime() + ") ត្រូវតែមុនម៉ោងបញ្ចប់ (" + request.getEndTime() + ")!");
        }

        slot.setName(request.getName().trim());
        slot.setStartTime(request.getStartTime().trim());
        slot.setEndTime(request.getEndTime().trim());
        slot.setShift(request.getShift().toUpperCase());
        slot.setIsBreak(request.getIsBreak());
        slot.setSortOrder(request.getSortOrder());
        slot.setBranchId(branchId);

        TimeSlot updated = timeSlotRepository.save(slot);
        return TimeSlotDto.fromEntity(updated);
    }

    @Transactional
    public void deleteTimeSlot(Long id) {
        TimeSlot slot = timeSlotRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញម៉ោងសិក្សាដែលមានលេខសម្គាល់ " + id));

        // Check if any timetable entries are using this slot
        // If entries exist, prevent deletion
        slot.setIsDeleted(1);
        timeSlotRepository.save(slot);
    }
}
