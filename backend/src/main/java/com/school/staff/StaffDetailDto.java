package com.school.staff;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO លម្អិតសម្រាប់បង្ហាញប្រវត្តិរូបពេញលេញរបស់បុគ្គលិក (Staff Full Profile)
 */
public record StaffDetailDto(
        Long id,
        String code,
        String nameKm,
        String nameEn,
        String gender,
        LocalDate dob,
        String phone,
        String email,
        String position,
        String department,
        LocalDate hireDate,
        String status,
        String photo,
        Long branchId,
        String branchNameKm,
        Long sysUserId,
        String sysUsername,
        String sysUserRole,
        List<StaffContractDto> contracts,
        List<StaffEducationDto> educations,
        List<StaffExperienceDto> experiences,
        List<StaffDocumentDto> documents,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffDetailDto fromEntity(
            Staff entity,
            String branchNameKm,
            String sysUsername,
            String sysUserRole,
            List<StaffContractDto> contracts,
            List<StaffEducationDto> educations,
            List<StaffExperienceDto> experiences,
            List<StaffDocumentDto> documents
    ) {
        return new StaffDetailDto(
                entity.getId(),
                entity.getCode(),
                entity.getNameKm(),
                entity.getNameEn(),
                entity.getGender(),
                entity.getDob(),
                entity.getPhone(),
                entity.getEmail(),
                entity.getPosition(),
                entity.getDepartment(),
                entity.getHireDate(),
                entity.getStatus(),
                entity.getPhoto(),
                entity.getBranchId(),
                branchNameKm,
                entity.getSysUserId(),
                sysUsername,
                sysUserRole,
                contracts != null ? contracts : List.of(),
                educations != null ? educations : List.of(),
                experiences != null ? experiences : List.of(),
                documents != null ? documents : List.of(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
