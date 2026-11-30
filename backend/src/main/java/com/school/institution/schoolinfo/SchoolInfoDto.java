package com.school.institution.schoolinfo;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានសាលារៀន
 */
public record SchoolInfoDto(
        Long id,
        String nameKm,
        String nameEn,
        String logo,
        String address,
        String phone,
        String email,
        String directorName,
        String stampImage,
        String signatureImage,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static SchoolInfoDto fromEntity(SchoolInfo entity) {
        return new SchoolInfoDto(
                entity.getId(),
                entity.getNameKm(),
                entity.getNameEn(),
                entity.getLogo(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getEmail(),
                entity.getDirectorName(),
                entity.getStampImage(),
                entity.getSignatureImage(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
