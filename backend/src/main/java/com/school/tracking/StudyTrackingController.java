package com.school.tracking;

import com.school.common.dto.ApiResponse;
import com.school.tracking.dto.ClassTrackingListDto;
import com.school.tracking.dto.SaveStudyTrackingRequest;
import com.school.tracking.dto.StudyTrackingDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * ឧបករណ៍បញ្ជា API សម្រាប់សៀវភៅតាមដានការសិក្សា (Study Tracking Controller)
 */
@RestController
@RequestMapping("/api/study-tracking")
@Tag(name = "Study Tracking", description = "សៀវភៅតាមដានការសិក្សាប្រចាំខែ (ទាញយកវត្តមាន និងពិន្ទុដោយស្វ័យប្រវត្តិ)")
public class StudyTrackingController {

    private final StudyTrackingService studyTrackingService;

    public StudyTrackingController(StudyTrackingService studyTrackingService) {
        this.studyTrackingService = studyTrackingService;
    }

    @GetMapping("/enrollment/{enrollmentId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកសៀវភៅតាមដានការសិក្សារបស់សិស្សប្រចាំខែ")
    public ResponseEntity<ApiResponse<StudyTrackingDto>> getStudentTracking(
            @PathVariable Long enrollmentId,
            @RequestParam(defaultValue = "2026-11") String month
    ) {
        StudyTrackingDto dto = studyTrackingService.getStudentTracking(enrollmentId, month);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកសៀវភៅតាមដានជោគជ័យ", dto));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកសៀវភៅតាមដានការសិក្សាសម្រាប់សិស្សទាំងអស់ក្នុងថ្នាក់ប្រចាំខែ")
    public ResponseEntity<ApiResponse<ClassTrackingListDto>> getClassTracking(
            @PathVariable Long classId,
            @RequestParam(defaultValue = "2026-11") String month
    ) {
        ClassTrackingListDto dto = studyTrackingService.getClassTracking(classId, month);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសៀវភៅតាមដានតាមថ្នាក់ជោគជ័យ", dto));
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "រក្សាទុកមតិយោបល់គ្រូ និងការចុះហត្ថលេខាលើសៀវភៅតាមដាន")
    public ResponseEntity<ApiResponse<StudyTrackingDto>> saveStudyTracking(
            @Valid @RequestBody SaveStudyTrackingRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "SYSTEM";
        StudyTrackingDto saved = studyTrackingService.saveStudyTracking(request, username);
        return ResponseEntity.ok(ApiResponse.ok("រក្សាទុកសៀវភៅតាមដានការសិក្សាជោគជ័យ", saved));
    }
}
