package com.school.institution.branch;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានសាខាសាលារៀន
 */
public record BranchDto(
        Long id,
        String nameKm,
        String nameEn,
        String code,
        String address,
        String phone,
        String email,
        Integer isActive,
        Integer isMain,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static BranchDto fromEntity(Branch entity) {
        return new BranchDto(
                entity.getId(),
                entity.getNameKm(),
                entity.getNameEn(),
                entity.getCode(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getEmail(),
                entity.getIsActive(),
                entity.getIsMain(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
