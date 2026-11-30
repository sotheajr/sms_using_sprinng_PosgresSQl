package com.school.timetable;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.timetable.dto.CreateTimeSlotRequest;
import com.school.timetable.dto.TimeSlotDto;
import com.school.timetable.dto.UpdateTimeSlotRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeSlotServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private TimetableEntryRepository timetableEntryRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    @Test
    @DisplayName("បង្កើតម៉ោងសិក្សាជោគជ័យ")
    void createTimeSlot_Success() {
        CreateTimeSlotRequest request = new CreateTimeSlotRequest();
        request.setName("ម៉ោងទី ១");
        request.setStartTime("07:00");
        request.setEndTime("07:45");
        request.setShift("MORNING");
        request.setIsBreak(0);
        request.setSortOrder(1);

        when(timeSlotRepository.existsByBranchIdAndShiftAndNameIgnoreCaseAndIsDeleted(any(), any(), any(), eq(0)))
                .thenReturn(false);

        TimeSlot saved = new TimeSlot("ម៉ោងទី ១", "07:00", "07:45", "MORNING", 0, 1);
        saved.setId(1L);
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(saved);

        TimeSlotDto result = timeSlotService.createTimeSlot(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ម៉ោងទី ១", result.getName());
        assertEquals("07:00", result.getStartTime());
        assertEquals("07:45", result.getEndTime());
    }

    @Test
    @DisplayName("បង្កើតម៉ោងសិក្សាឈ្មោះជាន់គ្នាត្រូវបដិសេធ")
    void createTimeSlot_DuplicateName_ThrowsBadRequestException() {
        CreateTimeSlotRequest request = new CreateTimeSlotRequest();
        request.setName("ម៉ោងទី ១");
        request.setStartTime("07:00");
        request.setEndTime("07:45");
        request.setShift("MORNING");

        when(timeSlotRepository.existsByBranchIdAndShiftAndNameIgnoreCaseAndIsDeleted(any(), any(), any(), eq(0)))
                .thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timeSlotService.createTimeSlot(request));
        assertTrue(ex.getMessage().contains("មានរួចហើយ"));
    }

    @Test
    @DisplayName("ម៉ោងចាប់ផ្តើមក្រោយម៉ោងបញ្ចប់ត្រូវបដិសេធ")
    void createTimeSlot_InvalidTimeRange_ThrowsBadRequestException() {
        CreateTimeSlotRequest request = new CreateTimeSlotRequest();
        request.setName("ម៉ោងទី ១");
        request.setStartTime("08:00");
        request.setEndTime("07:45");
        request.setShift("MORNING");

        when(timeSlotRepository.existsByBranchIdAndShiftAndNameIgnoreCaseAndIsDeleted(any(), any(), any(), eq(0)))
                .thenReturn(false);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timeSlotService.createTimeSlot(request));
        assertTrue(ex.getMessage().contains("ត្រូវតែមុនម៉ោងបញ្ចប់"));
    }
}
