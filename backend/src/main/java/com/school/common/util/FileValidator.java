package com.school.common.util;

import com.school.common.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * ឧបករណ៍ផ្ទៀងផ្ទាត់សុវត្ថិភាពការ Upload ឯកសារ (File Upload Security Validator)
 */
public final class FileValidator {

    private static final long DEFAULT_MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

    private static final List<String> DANGEROUS_EXTENSIONS = Arrays.asList(
            ".exe", ".bat", ".cmd", ".sh", ".ps1", ".vbs", ".js", ".jsp", ".jspx",
            ".php", ".jar", ".war", ".py", ".pl", ".cgi", ".dll", ".so", ".bin"
    );

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-excel",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private FileValidator() {}

    public static void validateImage(MultipartFile file) {
        validateBasic(file, DEFAULT_MAX_FILE_SIZE);

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("ឯកសាររូបភាពត្រូវតែជាទម្រង់ JPEG, PNG ឬ WebP ប៉ុណ្ណោះ");
        }
    }

    public static void validateDocument(MultipartFile file) {
        validateBasic(file, DEFAULT_MAX_FILE_SIZE);

        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_DOCUMENT_TYPES.contains(contentType.toLowerCase())
                && !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("ឯកសារត្រូវតែជាទម្រង់ PDF, Excel ឬរូបភាពប៉ុណ្ណោះ");
        }
    }

    public static void validateExcel(MultipartFile file) {
        validateBasic(file, 10 * 1024 * 1024); // 10 MB for excel

        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.toLowerCase().endsWith(".xlsx") && !fileName.toLowerCase().endsWith(".xls"))) {
            throw new BadRequestException("ឯកសារត្រូវតែជាទម្រង់ Excel (.xlsx ឬ .xls) ប៉ុណ្ណោះ");
        }
    }

    private static void validateBasic(MultipartFile file, long maxSizeBytes) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសឯកសារដែលត្រូវ Upload");
        }

        if (file.getSize() > maxSizeBytes) {
            long maxMb = maxSizeBytes / (1024 * 1024);
            throw new BadRequestException(String.format("ទំហំឯកសារមិនអាចលើសពី %d MB ឡើយ", maxMb));
        }

        String fileName = file.getOriginalFilename();
        if (fileName != null) {
            String lower = fileName.toLowerCase();
            for (String ext : DANGEROUS_EXTENSIONS) {
                if (lower.endsWith(ext)) {
                    throw new BadRequestException("មិនអនុញ្ញាតឱ្យ Upload ប្រភេទឯកសារគ្រោះថ្នាក់ឡើយ (" + ext + ")");
                }
            }
        }
    }
}
