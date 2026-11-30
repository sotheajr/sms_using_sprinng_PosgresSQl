package com.school.tracking;

import com.school.common.dto.ApiResponse;
import com.school.tracking.dto.CreateRecordEntryRequest;
import com.school.tracking.dto.CumulativeRecordBookDto;
import com.school.tracking.dto.StudentRecordEntryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * ឧបករណ៍បញ្ជា API សម្រាប់សៀវភៅសិក្ខាគារិក និងកំណត់ត្រាសិស្ស (Student Record Controller)
 */
@RestController
@RequestMapping("/api/student-records")
@Tag(name = "Student Record Book", description = "សៀវភៅសិក្ខាគារិក និងកំណត់ត្រាកិរិយាមារយាទ/វិន័យសិស្ស")
public class StudentRecordController {

    private final StudentRecordService studentRecordService;

    public StudentRecordController(StudentRecordService studentRecordService) {
        this.studentRecordService = studentRecordService;
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកសៀវភៅសិក្ខាគារិកពេញលេញរបស់សិស្ស (Cumulative Student Record Book)")
    public ResponseEntity<ApiResponse<CumulativeRecordBookDto>> getCumulativeRecordBook(
            @PathVariable Long studentId
    ) {
        CumulativeRecordBookDto book = studentRecordService.getCumulativeRecordBook(studentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកសៀវភៅសិក្ខាគារិកជោគជ័យ", book));
    }

    @PostMapping("/entry")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "បន្ថែមកំណត់ត្រាសិស្សថ្មី (កិរិយាមារយាទ, វិន័យ, ការផ្ទេរ, ការសរសើរ)")
    public ResponseEntity<ApiResponse<StudentRecordEntryDto>> addRecordEntry(
            @Valid @RequestBody CreateRecordEntryRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        StudentRecordEntryDto entry = studentRecordService.addRecordEntry(request, username);
        return ResponseEntity.ok(ApiResponse.ok("បន្ថែមកំណត់ត្រាសិស្សជោគជ័យ", entry));
    }

    @DeleteMapping("/entry/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "លុបកំណត់ត្រាសិស្ស (Soft Delete)")
    public ResponseEntity<ApiResponse<Void>> deleteRecordEntry(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        studentRecordService.deleteRecordEntry(id, username);
        return ResponseEntity.ok(ApiResponse.ok("លុបកំណត់ត្រាសិស្សជោគជ័យ", null));
    }
}
