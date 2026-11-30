package com.school.common.audit;

import com.school.common.dto.ApiResponse;
import com.school.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller សម្រាប់គ្រប់គ្រង និងតាមដានកំណត់ត្រាសវនកម្ម (Audit Logs Controller)
 * អនុញ្ញាតឱ្យតែ SCHOOL_DIRECTOR និង DEVELOPER ប៉ុណ្ណោះដែលអាចចូលប្រើប្រាស់បាន (Read-only)
 */
@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR')")
@Tag(name = "កំណត់ត្រាសវនកម្ម (Audit Logs)", description = "APIs សម្រាប់តាមដាន និងទាញយកកំណត់ត្រាសវនកម្មទូទាំងប្រព័ន្ធ (Read-only)")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final AuditLogExcelService auditLogExcelService;

    public AuditLogController(AuditLogService auditLogService, AuditLogExcelService auditLogExcelService) {
        this.auditLogService = auditLogService;
        this.auditLogExcelService = auditLogExcelService;
    }

    /**
     * ស្វែងរក និងទាញយកបញ្ជីកំណត់ត្រាសវនកម្ម តាមទំព័រ និងលក្ខខណ្ឌចម្រុះ
     */
    @GetMapping
    @Operation(summary = "ស្វែងរកកំណត់ត្រាសវនកម្ម", description = "ទាញយកបញ្ជីសវនកម្មដោយមាន Pagination, Filters (user, action, table, date range) និង Search")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponseDto>>> getAuditLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String table,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PageResponse<AuditLogResponseDto> response = auditLogService.getAuditLogs(
                username, action, table, startDate, endDate, search, page, size, sortField, sortDir
        );
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកបញ្ជីសវនកម្មជោគជ័យ", response));
    }

    /**
     * ទាញយកព័ត៌មានលម្អិតនៃកំណត់ត្រាសវនកម្មនីមួយៗ (រួមមាន Old vs New JSON values)
     */
    @GetMapping("/{id}")
    @Operation(summary = "ព័ត៌មានលម្អិតសវនកម្ម", description = "ទាញយកព័ត៌មានលម្អិតនៃកំណត់ត្រាសវនកម្មតាម ID")
    public ResponseEntity<ApiResponse<AuditLogResponseDto>> getAuditLogById(@PathVariable Long id) {
        AuditLogResponseDto dto = auditLogService.getAuditLogById(id);
        return ResponseEntity.ok(ApiResponse.ok("ទាញយកព័ត៌មានលម្អិតសវនកម្មជោគជ័យ", dto));
    }

    /**
     * នាំចេញកំណត់ត្រាសវនកម្មជាឯកសារ Excel (.xlsx)
     */
    @GetMapping("/export/excel")
    @Operation(summary = "Export សវនកម្មជា Excel", description = "ទាញយកកំណត់ត្រាសវនកម្មដែលបានច្រោះជាឯកសារ Excel")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String table,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search
    ) {
        List<AuditLogResponseDto> logs = auditLogService.getAuditLogsForExport(username, action, table, startDate, endDate, search);
        byte[] excelBytes = auditLogExcelService.exportAuditLogsToExcel(logs);

        String filename = "audit_logs_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }
}
