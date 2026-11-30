package com.school.staff;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញបទពិសោធន៍ការងារ
 */
public record StaffExperienceDto(
        Long id,
        Long staffId,
        String institutionName,
        String position,
        LocalDate startDate,
        LocalDate endDate,
        String description,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffExperienceDto fromEntity(StaffExperience entity) {
        return new StaffExperienceDto(
                entity.getId(),
                entity.getStaff() != null ? entity.getStaff().getId() : null,
                entity.getInstitutionName(),
                entity.getPosition(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
