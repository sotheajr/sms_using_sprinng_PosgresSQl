package com.school.timetable;

import com.school.common.dto.ApiResponse;
import com.school.timetable.dto.CreateTimetableEntryRequest;
import com.school.timetable.dto.TimetableEntryDto;
import com.school.timetable.dto.TimetableGridDto;
import com.school.timetable.dto.UpdateTimetableEntryRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller សម្រាប់គ្រប់គ្រងកាលវិភាគបង្រៀន & រៀន (Timetable Controller)
 */
@RestController
@RequestMapping("/api/timetable")
@Tag(name = "គ្រប់គ្រងកាលវិភាគបង្រៀន (Timetable Management)", description = "APIs សម្រាប់ទាញយកកាលវិភាគតាមថ្នាក់ គ្រូ បន្ទប់ និងចាត់ចែងក្រឡាកាលវិភាគ")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @GetMapping("/class/{classId}")
    @Operation(summary = "ទាញយកកាលវិភាគប្រចាំសប្តាហ៍តាមថ្នាក់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TimetableGridDto>> getClassTimetable(@PathVariable Long classId) {
        TimetableGridDto grid = timetableService.getClassTimetable(classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកាលវិភាគថ្នាក់រៀនជោគជ័យ", grid));
    }

    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "ទាញយកកាលវិភាគប្រចាំសប្តាហ៍តាមគ្រូបង្រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TimetableGridDto>> getTeacherTimetable(
            @PathVariable Long teacherId,
            @RequestParam(required = false) Long academicYearId
    ) {
        TimetableGridDto grid = timetableService.getTeacherTimetable(teacherId, academicYearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកាលវិភាគគ្រូបង្រៀនជោគជ័យ", grid));
    }

    @GetMapping("/room/{roomId}")
    @Operation(summary = "ទាញយកកាលវិភាគប្រចាំសប្តាហ៍តាមបន្ទប់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TimetableGridDto>> getRoomTimetable(
            @PathVariable Long roomId,
            @RequestParam(required = false) Long academicYearId
    ) {
        TimetableGridDto grid = timetableService.getRoomTimetable(roomId, academicYearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកាលវិភាគបន្ទប់រៀនជោគជ័យ", grid));
    }

    @PostMapping("/entries")
    @Operation(summary = "បង្កើត ឬចាត់ចែងក្រឡាកាលវិភាគថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<TimetableEntryDto>> createEntry(@Valid @RequestBody CreateTimetableEntryRequest request) {
        TimetableEntryDto dto = timetableService.createEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("បានចាត់ចែងក្រឡាកាលវិភាគដោយជោគជ័យ", dto));
    }

    @PutMapping("/entries/{id}")
    @Operation(summary = "កែប្រែក្រឡាកាលវិភាគ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<TimetableEntryDto>> updateEntry(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTimetableEntryRequest request
    ) {
        TimetableEntryDto dto = timetableService.updateEntry(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែក្រឡាកាលវិភាគដោយជោគជ័យ", dto));
    }

    @DeleteMapping("/entries/{id}")
    @Operation(summary = "លុបក្រឡាកាលវិភាគ")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteEntry(@PathVariable Long id) {
        timetableService.deleteEntry(id);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបក្រឡាកាលវិភាគដោយជោគជ័យ", null));
    }
}
