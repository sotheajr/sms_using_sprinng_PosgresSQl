package com.school.calendar;

import com.school.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/calendar")
@Tag(name = "ផែនការណ៍ និងប្រតិទិនសាលា (School Calendar & Events)", description = "APIs សម្រាប់គ្រប់គ្រងព្រឹត្តិការណ៍សាលា ថ្ងៃឈប់សម្រាក និងកាលវិភាគប្រឡង")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/events")
    @Operation(summary = "ទាញយកព្រឹត្តិការណ៍តាមចន្លោះកាលបរិច្ឆេទសម្រាប់ប្រតិទិន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER', 'LIBRARIAN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<SchoolEventDto>>> getEvents(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<SchoolEventDto> events = calendarService.getEventsBetween(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព្រឹត្តិការណ៍ប្រតិទិនជោគជ័យ", events));
    }

    @GetMapping("/events/all")
    @Operation(summary = "ទាញយកបញ្ជីព្រឹត្តិការណ៍ទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<SchoolEventDto>>> getAllEvents(
            @RequestParam(required = false) Long branchId
    ) {
        List<SchoolEventDto> events = calendarService.getAllEvents(branchId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីព្រឹត្តិការណ៍ទាំងអស់ជោគជ័យ", events));
    }

    @GetMapping("/events/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតព្រឹត្តិការណ៍")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<SchoolEventDto>> getEventById(@PathVariable Long id) {
        SchoolEventDto event = calendarService.getEventById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានព្រឹត្តិការណ៍ជោគជ័យ", event));
    }

    @PostMapping("/events")
    @Operation(summary = "បង្កើតព្រឹត្តិការណ៍ ឬថ្ងៃឈប់សម្រាកថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolEventDto>> createEvent(
            @Valid @RequestBody CreateSchoolEventRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        SchoolEventDto created = calendarService.createEvent(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បានបង្កើតព្រឹត្តិការណ៍ជោគជ័យ", created));
    }

    @PutMapping("/events/{id}")
    @Operation(summary = "កែប្រែព្រឹត្តិការណ៍")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolEventDto>> updateEvent(
            @PathVariable Long id,
            @RequestBody UpdateSchoolEventRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        SchoolEventDto updated = calendarService.updateEvent(id, request, username);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព្រឹត្តិការណ៍ជោគជ័យ", updated));
    }

    @DeleteMapping("/events/{id}")
    @Operation(summary = "លុបព្រឹត្តិការណ៍ (Soft Delete)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        calendarService.deleteEvent(id, username);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបព្រឹត្តិការណ៍ជោគជ័យ", null));
    }
}
