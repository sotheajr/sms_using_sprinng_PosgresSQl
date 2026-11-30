package com.school.staff;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញកិច្ចសន្យាការងារ
 */
public record StaffContractDto(
        Long id,
        Long staffId,
        String contractType,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal salary,
        String currency,
        String status,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffContractDto fromEntity(StaffContract entity) {
        return new StaffContractDto(
                entity.getId(),
                entity.getStaff() != null ? entity.getStaff().getId() : null,
                entity.getContractType(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getSalary(),
                entity.getCurrency(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
