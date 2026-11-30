package com.school.common.file;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;

/**
 * Controller សម្រាប់ទាញយក និងបង្ហាញឯកសាររូបភាពដែលបាន Upload
 */
@RestController
@RequestMapping("/api/files")
@Tag(name = "ការទាញយកឯកសារ (File Access)", description = "APIs សម្រាប់ទាញយក និងបង្ហាញរូបភាពដែលបាន Upload")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/{subDirectory}/{fileName:.+}")
    @Operation(summary = "បង្ហាញរូបភាព ឬទាញយកឯកសារ", description = "ទាញយករូបភាពតាមឈ្មោះឯកសារ និងថតរង")
    public ResponseEntity<Resource> getFile(
            @PathVariable String subDirectory,
            @PathVariable String fileName
    ) {
        Resource resource = fileStorageService.loadFileAsResource(subDirectory, fileName);

        String contentType = null;
        try {
            contentType = Files.probeContentType(resource.getFile().toPath());
        } catch (IOException ignored) {}

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(resource);
    }
}
