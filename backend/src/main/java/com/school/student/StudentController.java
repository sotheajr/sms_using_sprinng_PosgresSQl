package com.school.student;

import com.school.common.dto.ApiResponse;
import com.school.student.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST Controller សម្រាប់គ្រប់គ្រងសិស្សានុសិស្ស (Student Controller)
 */
@RestController
@RequestMapping("/api/students")
@Tag(name = "Student Management", description = "គ្រប់គ្រងបញ្ជីសិស្សានុសិស្ស អាណាព្យាបាល នាំចូល និងនាំចេញ Excel")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ស្វែងរក និងច្រោះបញ្ជីសិស្ស")
    public ResponseEntity<ApiResponse<Page<StudentDto>>> searchStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long gradeId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<StudentDto> page = studentService.searchStudents(keyword, status, branchId, classId, gradeId, pageable);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសិស្សជោគជ័យ", page));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "មើលព័ត៌មានលម្អិតសិស្ស")
    public ResponseEntity<ApiResponse<StudentDetailDto>> getStudentDetail(@PathVariable Long id) {
        StudentDetailDto detail = studentService.getStudentDetail(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានលម្អិតសិស្សជោគជ័យ", detail));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "បង្កើតសិស្សថ្មី")
    public ResponseEntity<ApiResponse<StudentDetailDto>> createStudent(
            @Valid @RequestBody CreateStudentRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StudentDetailDto created = studentService.createStudent(request, username, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("បានបង្កើតសិស្សថ្មីជោគជ័យ", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "កែប្រែព័ត៌មានសិស្ស")
    public ResponseEntity<ApiResponse<StudentDetailDto>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        StudentDetailDto updated = studentService.updateStudent(id, request, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("បានកែប្រែព័ត៌មានសិស្សជោគជ័យ", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "លុបសិស្ស")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        studentService.deleteStudent(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("បានលុបសិស្សជោគជ័យ", null));
    }

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "នាំចេញបញ្ជីសិស្សជាឯកសារ Excel")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long gradeId
    ) {
        byte[] excelData = studentService.exportToExcel(keyword, status, branchId, classId, gradeId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"students.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "នាំចូលសិស្សពីឯកសារ Excel ជាមួយរបាយការណ៍កំហុសលម្អិត")
    public ResponseEntity<ApiResponse<ExcelImportResultDto>> importStudents(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "branchId", required = false) Long branchId,
            @RequestParam(value = "classId", required = false) Long classId,
            @RequestParam(value = "academicYearId", required = false) Long academicYearId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        String clientIp = servletRequest.getRemoteAddr();
        ExcelImportResultDto result = studentService.importStudentsFromExcel(
                file, branchId, classId, academicYearId, username, clientIp
        );
        return ResponseEntity.ok(ApiResponse.ok("ការនាំចូលបានបញ្ចប់", result));
    }

    @GetMapping("/template")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_OFFICER')")
    @Operation(summary = "ទាញយកគំរូនាំចូលសិស្ស Excel")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] templateData = studentService.generateImportTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"student_import_template.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(templateData);
    }
}
