package com.school.transport;

import com.school.common.dto.ApiResponse;
import com.school.transport.dto.*;
import com.school.user.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transport/bus")
@Tag(name = "សេវាដឹកជញ្ជូនរថយន្តក្រុង (School Bus Transportation)", description = "APIs គ្រប់គ្រងខ្សែរត់ ចំណត និងការចាត់ចែងសិស្សជិះរថយន្ត")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    // ==========================================
    // ១. ខ្សែរត់រថយន្ត (Bus Routes)
    // ==========================================
    @GetMapping("/routes")
    @Operation(summary = "ទាញយកបញ្ជីខ្សែរត់រថយន្តទាំងអស់")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<BusRouteDto>>> getRoutes(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly
    ) {
        List<BusRouteDto> routes = activeOnly ? busService.getActiveRoutes() : busService.getAllRoutes();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីខ្សែរត់រថយន្តជោគជ័យ", routes));
    }

    @GetMapping("/routes/{id}")
    @Operation(summary = "ទាញយកព័ត៌មានលម្អិតខ្សែរត់រថយន្តតាម ID")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<BusRouteDto>> getRouteById(@PathVariable Long id) {
        BusRouteDto route = busService.getRouteById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានខ្សែរត់ជោគជ័យ", route));
    }

    @PostMapping("/routes")
    @Operation(summary = "បង្កើតខ្សែរត់រថយន្តថ្មី")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BusRouteDto>> createRoute(
            @Valid @RequestBody CreateBusRouteRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        BusRouteDto created = busService.createRoute(req, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បង្កើតខ្សែរត់រថយន្តបានជោគជ័យ", created));
    }

    @PutMapping("/routes/{id}")
    @Operation(summary = "កែប្រែព័ត៌មានខ្សែរត់រថយន្ត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BusRouteDto>> updateRoute(
            @PathVariable Long id,
            @Valid @RequestBody CreateBusRouteRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        BusRouteDto updated = busService.updateRoute(id, req, user);
        return ResponseEntity.ok(ApiResponse.ok("កែប្រែខ្សែរត់រថយន្តបានជោគជ័យ", updated));
    }

    @DeleteMapping("/routes/{id}")
    @Operation(summary = "លុបខ្សែរត់រថយន្ត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRoute(@PathVariable Long id) {
        busService.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.ok("លុបខ្សែរត់រថយន្តបានជោគជ័យ", null));
    }

    // ==========================================
    // ២. ការចាត់ចែងសិស្សជិះរថយន្ត (Bus Assignments)
    // ==========================================
    @GetMapping("/assignments")
    @Operation(summary = "ទាញយកបញ្ជីការចាត់ចែងសិស្សជិះរថយន្ត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<BusAssignmentDto>>> getAssignments(
            @RequestParam(required = false) Long routeId
    ) {
        List<BusAssignmentDto> assignments = routeId != null
                ? busService.getAssignmentsByRoute(routeId)
                : busService.getAllAssignments();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីចាត់ចែងសិស្សជិះរថយន្តជោគជ័យ", assignments));
    }

    @PostMapping("/assignments")
    @Operation(summary = "ចាត់ចែងសិស្សម្នាក់ឱ្យជិះរថយន្ត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BusAssignmentDto>> assignStudent(
            @Valid @RequestBody AssignStudentBusRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        BusAssignmentDto assigned = busService.assignStudent(req, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("ចាត់ចែងសិស្សជិះរថយន្តបានជោគជ័យ", assigned));
    }

    @PostMapping("/assignments/bulk")
    @Operation(summary = "ចាត់ចែងសិស្សជាក្រុមឱ្យជិះរថយន្ត (Bulk Assign)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BulkAssignBusResultDto>> bulkAssignStudents(
            @Valid @RequestBody BulkAssignBusRequest req,
            @AuthenticationPrincipal SysUser user
    ) {
        BulkAssignBusResultDto result = busService.bulkAssignStudents(req, user);
        return ResponseEntity.ok(ApiResponse.ok(result.getMessage(), result));
    }

    @PutMapping("/assignments/{id}/end")
    @Operation(summary = "បញ្ចប់ការជិះរថយន្តរបស់សិស្ស (End Assignment)")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<BusAssignmentDto>> endAssignment(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        BusAssignmentDto ended = busService.endAssignment(id, endDate);
        return ResponseEntity.ok(ApiResponse.ok("បានបញ្ចប់ការជិះរថយន្តរបស់សិស្សបានជោគជ័យ", ended));
    }

    @DeleteMapping("/assignments/{id}")
    @Operation(summary = "បោះបង់ការចាត់ចែងសិស្សជិះរថយន្ត")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancelAssignment(@PathVariable Long id) {
        busService.cancelAssignment(id);
        return ResponseEntity.ok(ApiResponse.ok("បោះបង់ការចាត់ចែងសិស្សជិះរថយន្តបានជោគជ័យ", null));
    }
}
