package com.school.staff;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញបញ្ជីបុគ្គលិក និងគ្រូបង្រៀន
 */
public record StaffDto(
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
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static StaffDto fromEntity(Staff entity, String branchNameKm, String sysUsername) {
        return new StaffDto(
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
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
