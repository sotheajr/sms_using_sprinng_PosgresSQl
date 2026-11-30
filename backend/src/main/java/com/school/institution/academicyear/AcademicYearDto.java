package com.school.institution.academicyear;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO សម្រាប់បង្ហាញទិន្នន័យឆ្នាំសិក្សា
 */
public record AcademicYearDto(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Integer isCurrent,
        List<TermDto> terms,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static AcademicYearDto fromEntity(AcademicYear entity) {
        List<TermDto> termDtos = entity.getTerms() != null ?
                entity.getTerms().stream()
                        .filter(t -> t.getIsDeleted() == 0)
                        .map(TermDto::fromEntity)
                        .toList() : List.of();

        return new AcademicYearDto(
                entity.getId(),
                entity.getName(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getIsCurrent(),
                termDtos,
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
