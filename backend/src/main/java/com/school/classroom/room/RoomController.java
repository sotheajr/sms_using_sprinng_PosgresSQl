package com.school.classroom.room;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រងបន្ទប់រៀន
 */
@RestController
@RequestMapping("/api/rooms")
@Tag(name = "គ្រប់គ្រងបន្ទប់រៀន (Room Management)", description = "APIs សម្រាប់ស្វែងរក បង្កើត កែប្រែ និងលុបបន្ទប់រៀន")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    @Operation(summary = "ស្វែងរក និងទាញយកបញ្ជីបន្ទប់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<RoomDto>>> getRooms(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<RoomDto> result = roomService.searchRooms(keyword, type, branchId, pageable);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីបន្ទប់រៀនជោគជ័យ", result));
    }

    @GetMapping("/active")
    @Operation(summary = "ទាញយកបញ្ជីបន្ទប់សកម្មទាំងអស់ សម្រាប់ Dropdown ជ្រើសរើសក្នុងថ្នាក់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<List<RoomDto>>> getActiveRooms(@RequestParam(required = false) Long branchId) {
        List<RoomDto> list = roomService.getAllActiveRooms(branchId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីបន្ទប់សកម្មជោគជ័យ", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានបន្ទប់តាម ID")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<RoomDto>> getRoomById(@PathVariable Long id) {
        RoomDto dto = roomService.getRoomById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានបន្ទប់ជោគជ័យ", dto));
    }

    @PostMapping
    @Operation(summary = "បង្កើតបន្ទប់រៀនថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<RoomDto>> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        RoomDto dto = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("បានបង្កើតបន្ទប់ថ្មីដោយជោគជ័យ", dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "កែប្រែព័ត៌មានបន្ទប់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<RoomDto>> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoomRequest request
    ) {
        RoomDto dto = roomService.updateRoom(id, request);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មានបន្ទប់ដោយជោគជ័យ", dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "លុបបន្ទប់រៀន")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបបន្ទប់ដោយជោគជ័យ", null));
    }
}
