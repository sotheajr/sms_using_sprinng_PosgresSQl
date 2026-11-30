package com.school.institution.academicyear;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញទិន្នន័យឆមាសសិក្សា
 */
public record TermDto(
        Long id,
        Long academicYearId,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Integer termOrder,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static TermDto fromEntity(Term entity) {
        return new TermDto(
                entity.getId(),
                entity.getAcademicYear() != null ? entity.getAcademicYear().getId() : null,
                entity.getName(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getTermOrder(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
