package com.school.timetable;

import com.school.common.dto.ApiResponse;
import com.school.timetable.dto.CreateTimeSlotRequest;
import com.school.timetable.dto.TimeSlotDto;
import com.school.timetable.dto.UpdateTimeSlotRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រងម៉ោងសិក្សា (TimeSlot Controller)
 */
@RestController
@RequestMapping("/api/time-slots")
@Tag(name = "គ្រប់គ្រងម៉ោងសិក្សា (Time Slots)", description = "APIs សម្រាប់ទាញយក បង្កើត កែប្រែ និងលុបម៉ោងសិក្សា")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @GetMapping
    @Operation(summary = "ទាញយកបញ្ជីម៉ោងសិក្សា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<TimeSlotDto>>> getTimeSlots(@RequestParam(required = false) String shift) {
        List<TimeSlotDto> list = timeSlotService.getAllTimeSlots(shift);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីម៉ោងសិក្សាជោគជ័យ", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតម៉ោងសិក្សា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TimeSlotDto>> getTimeSlotById(@PathVariable Long id) {
        TimeSlotDto dto = timeSlotService.getTimeSlotById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានម៉ោងសិក្សាជោគជ័យ", dto));
    }

    @PostMapping
    @Operation(summary = "បង្កើតម៉ោងសិក្សាថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<TimeSlotDto>> createTimeSlot(@Valid @RequestBody CreateTimeSlotRequest request) {
        TimeSlotDto dto = timeSlotService.createTimeSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("បានបង្កើតម៉ោងសិក្សាថ្មីដោយជោគជ័យ", dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "កែប្រែព័ត៌មានម៉ោងសិក្សា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<TimeSlotDto>> updateTimeSlot(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTimeSlotRequest request
    ) {
        TimeSlotDto dto = timeSlotService.updateTimeSlot(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មានម៉ោងសិក្សាដោយជោគជ័យ", dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "លុបម៉ោងសិក្សា")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTimeSlot(@PathVariable Long id) {
        timeSlotService.deleteTimeSlot(id);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបម៉ោងសិក្សាដោយជោគជ័យ", null));
    }
}
