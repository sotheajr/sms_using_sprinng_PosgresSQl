package com.school.score;

import com.school.common.dto.ApiResponse;
import com.school.score.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scores")
@Tag(name = "Score & Ranking Management", description = "គ្រប់គ្រងពិន្ទុសិស្ស ការចាក់សោ គណនាចំណាត់ថ្នាក់ តារាងកិត្តិយស និងព្រឹត្តិបត្រពិន្ទុ")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    // =========================================================================
    // ១. ការប្រឡង (Exams)
    // =========================================================================

    @GetMapping("/exams")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')")
    @Operation(summary = "ទាញយកបញ្ជីការប្រឡង")
    public ResponseEntity<ApiResponse<List<ExamDto>>> getExams(
            @RequestParam(required = false) Long academicYearId
    ) {
        List<ExamDto> list = scoreService.getExams(academicYearId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីការប្រឡងជោគជ័យ", list));
    }

    @PostMapping("/exams")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "បង្កើតការប្រឡងថ្មី")
    public ResponseEntity<ApiResponse<ExamDto>> createExam(
            @Valid @RequestBody CreateExamRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        ExamDto created = scoreService.createExam(req, username);
        return ResponseEntity.ok(ApiResponse.ok("បង្កើតការប្រឡងជោគជ័យ", created));
    }

    // =========================================================================
    // ២. កម្រិតពិន្ទុ និងនិទ្ទេស (Grading Scales)
    // =========================================================================

    @GetMapping("/grading-scales")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកកម្រិតពិន្ទុ និងនិទ្ទេស")
    public ResponseEntity<ApiResponse<List<GradingScaleDto>>> getGradingScales() {
        List<GradingScaleDto> list = scoreService.getGradingScales();
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកកម្រិតពិន្ទុជោគជ័យ", list));
    }

    // =========================================================================
    // ៣. ក្រឡាបញ្ជូលពិន្ទុ (Score Grid)
    // =========================================================================

    @GetMapping("/grid")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកក្រឡាបញ្ចូលពិន្ទុតាម ថ្នាក់ x មុខវិជ្ជា x ការប្រឡង")
    public ResponseEntity<ApiResponse<ScoreGridDto>> getScoreGrid(
            @RequestParam Long examId,
            @RequestParam Long classId,
            @RequestParam Long subjectId
    ) {
        ScoreGridDto grid = scoreService.getScoreGrid(examId, classId, subjectId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកក្រឡាបញ្ចូលពិន្ទុជោគជ័យ", grid));
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "រក្សាទុកពិន្ទុសិស្ស")
    public ResponseEntity<ApiResponse<Void>> saveScores(
            @Valid @RequestBody SaveScoresRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        scoreService.saveScores(req, username);
        return ResponseEntity.ok(ApiResponse.ok("រក្សាទុកពិន្ទុដោយជោគជ័យ", null));
    }

    // =========================================================================
    // ៤. ការចាក់សោ & ដោះសោពិន្ទុ (Lock / Unlock)
    // =========================================================================

    @GetMapping("/lock-status")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ពិនិត្យស្ថានភាពចាក់សោពិន្ទុ")
    public ResponseEntity<ApiResponse<LockStatusDto>> getLockStatus(
            @RequestParam Long examId,
            @RequestParam Long classId
    ) {
        LockStatusDto status = scoreService.getLockStatus(examId, classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកស្ថានភាពចាក់សោជោគជ័យ", status));
    }

    @PostMapping("/lock")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ចាក់សោពិន្ទុ (Lock Scores)")
    public ResponseEntity<ApiResponse<Void>> lockScores(
            @Valid @RequestBody LockScoreRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        boolean hasPrivilege = checkPrivilege(userDetails);
        scoreService.lockScores(req.getExamId(), req.getClassId(), username, hasPrivilege);
        return ResponseEntity.ok(ApiResponse.ok("ចាក់សោពិន្ទុដោយជោគជ័យ", null));
    }

    @PostMapping("/unlock")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN')")
    @Operation(summary = "ដោះសោពិន្ទុ (Unlock Scores with Audit Log)")
    public ResponseEntity<ApiResponse<Void>> unlockScores(
            @Valid @RequestBody UnlockScoreRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        boolean hasPrivilege = checkPrivilege(userDetails);
        scoreService.unlockScores(req.getExamId(), req.getClassId(), req.getReason(), username, hasPrivilege);
        return ResponseEntity.ok(ApiResponse.ok("ដោះសោពិន្ទុដោយជោគជ័យ", null));
    }

    // =========================================================================
    // ៥. គណនាលទ្ធផល សរុប មធ្យមភាគ និងចំណាត់ថ្នាក់ (Compute Results)
    // =========================================================================

    @PostMapping("/compute-results")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "គណនាលទ្ធផល សរុប មធ្យមភាគ និងចំណាត់ថ្នាក់")
    public ResponseEntity<ApiResponse<ClassResultSheetDto>> computeResults(
            @RequestParam Long examId,
            @RequestParam Long classId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        ClassResultSheetDto result = scoreService.computeResults(examId, classId, username);
        return ResponseEntity.ok(ApiResponse.ok("គណនាចំណាត់ថ្នាក់ និងលទ្ធផលប្រឡងជោគជ័យ", result));
    }

    // =========================================================================
    // ៦. តារាងពិន្ទុរួមប្រចាំថ្នាក់ (Class Result Sheet)
    // =========================================================================

    @GetMapping("/class-result-sheet")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកតារាងពិន្ទុរួមប្រចាំថ្នាក់")
    public ResponseEntity<ApiResponse<ClassResultSheetDto>> getClassResultSheet(
            @RequestParam Long examId,
            @RequestParam Long classId
    ) {
        ClassResultSheetDto sheet = scoreService.getClassResultSheet(examId, classId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកតារាងពិន្ទុរួមជោគជ័យ", sheet));
    }

    // =========================================================================
    // ៧. តារាងកិត្តិយស (Honor Roll)
    // =========================================================================

    @GetMapping("/honor-roll")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកតារាងកិត្តិយស (Top N Students)")
    public ResponseEntity<ApiResponse<List<HonorRollItemDto>>> getHonorRoll(
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long academicYearId,
            @RequestParam(required = false) Integer topN
    ) {
        List<HonorRollItemDto> list = scoreService.getHonorRoll(examId, classId, academicYearId, topN);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកតារាងកិត្តិយសជោគជ័យ", list));
    }

    // =========================================================================
    // ៨. ព្រឹត្តិបត្រពិន្ទុ / សន្លឹកពិន្ទុ (Report Card)
    // =========================================================================

    @GetMapping("/report-card")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកទិន្នន័យព្រឹត្តិបត្រពិន្ទុសិស្ស (Printable Khmer Report Card)")
    public ResponseEntity<ApiResponse<ReportCardDto>> getReportCard(
            @RequestParam Long examId,
            @RequestParam Long enrollmentId
    ) {
        ReportCardDto card = scoreService.getReportCard(examId, enrollmentId);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព្រឹត្តិបត្រពិន្ទុជោគជ័យ", card));
    }

    // =========================================================================
    // ៩. នាំចេញ & នាំចូល Excel (Excel Import & Export)
    // =========================================================================

    @GetMapping("/export/template")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "ទាញយកគំរូ Excel សម្រាប់បញ្ចូលពិន្ទុ")
    public ResponseEntity<byte[]> exportScoreTemplate(
            @RequestParam Long examId,
            @RequestParam Long classId,
            @RequestParam Long subjectId
    ) {
        byte[] data = scoreService.exportScoreTemplateToExcel(examId, classId, subjectId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"score_template.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "នាំចូលពិន្ទុពីឯកសារ Excel")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importScores(
            @RequestParam Long examId,
            @RequestParam Long classId,
            @RequestParam Long subjectId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        Map<String, Object> result = scoreService.importScoresFromExcel(examId, classId, subjectId, file, username);
        return ResponseEntity.ok(ApiResponse.ok("ដំណើរការនាំចូលពិន្ទុបានបញ្ចប់", result));
    }

    @GetMapping("/export/class-result-sheet")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'ACADEMIC_ADMIN', 'TEACHER')")
    @Operation(summary = "នាំចេញតារាងពិន្ទុរួមប្រចាំថ្នាក់ជា Excel")
    public ResponseEntity<byte[]> exportClassResultSheet(
            @RequestParam Long examId,
            @RequestParam Long classId
    ) {
        byte[] data = scoreService.exportClassResultSheetToExcel(examId, classId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"class_result_sheet.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    private boolean checkPrivilege(UserDetails userDetails) {
        if (userDetails == null || userDetails.getAuthorities() == null) {
            return false;
        }
        Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .collect(Collectors.toSet());
        return roles.contains("DEVELOPER") || roles.contains("SCHOOL_DIRECTOR") || roles.contains("ACADEMIC_ADMIN");
    }
}
