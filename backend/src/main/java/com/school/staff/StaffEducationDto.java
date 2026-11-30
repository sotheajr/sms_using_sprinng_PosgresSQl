package com.school.staff;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញកម្រិតវប្បធម៌ និងការអប់រំ
 */
public record StaffEducationDto(
        Long id,
        Long staffId,
        String degree,
        String institution,
        String major,
        Integer graduatedYear,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffEducationDto fromEntity(StaffEducation entity) {
        return new StaffEducationDto(
                entity.getId(),
                entity.getStaff() != null ? entity.getStaff().getId() : null,
                entity.getDegree(),
                entity.getInstitution(),
                entity.getMajor(),
                entity.getGraduatedYear(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
