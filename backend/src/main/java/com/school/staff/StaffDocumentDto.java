package com.school.staff;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញឯកសារភ្ជាប់បុគ្គលិក
 */
public record StaffDocumentDto(
        Long id,
        Long staffId,
        String documentName,
        String fileUrl,
        String fileType,
        Long fileSize,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffDocumentDto fromEntity(StaffDocument entity) {
        return new StaffDocumentDto(
                entity.getId(),
                entity.getStaff() != null ? entity.getStaff().getId() : null,
                entity.getDocumentName(),
                entity.getFileUrl(),
                entity.getFileType(),
                entity.getFileSize(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
