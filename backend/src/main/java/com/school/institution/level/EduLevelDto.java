package com.school.institution.level;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO សម្រាប់បង្ហាញទិន្នន័យកម្រិតសិក្សា (EduLevel)
 */
public record EduLevelDto(
        Long id,
        String nameKm,
        String nameEn,
        Integer sortOrder,
        int gradeCount,
        List<GradeDto> grades,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static EduLevelDto fromEntity(EduLevel entity, List<GradeDto> gradeDtos) {
        return new EduLevelDto(
                entity.getId(),
                entity.getNameKm(),
                entity.getNameEn(),
                entity.getSortOrder(),
                gradeDtos != null ? gradeDtos.size() : 0,
                gradeDtos != null ? gradeDtos : List.of(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
