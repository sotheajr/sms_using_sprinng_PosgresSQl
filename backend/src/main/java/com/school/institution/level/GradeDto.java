package com.school.institution.level;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញទិន្នន័យថ្នាក់រៀន (Grade)
 */
public record GradeDto(
        Long id,
        Long eduLevelId,
        String eduLevelNameKm,
        String nameKm,
        Integer sortOrder,
        Long nextGradeId,
        String nextGradeNameKm,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static GradeDto fromEntity(Grade entity, String nextGradeNameKm) {
        return new GradeDto(
                entity.getId(),
                entity.getEduLevel() != null ? entity.getEduLevel().getId() : null,
                entity.getEduLevel() != null ? entity.getEduLevel().getNameKm() : null,
                entity.getNameKm(),
                entity.getSortOrder(),
                entity.getNextGradeId(),
                nextGradeNameKm,
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
