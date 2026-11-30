package com.school.staff;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request សម្រាប់កែប្រែព័ត៌មានបុគ្គលិក
 */
public record UpdateStaffRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះបុគ្គលិកជាភាសាខ្មែរ")
        @Size(max = 100, message = "ឈ្មោះបុគ្គលិកមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String nameKm,

        @Size(max = 100, message = "ឈ្មោះបុគ្គលិកជាភាសាអង់គ្លេសមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String nameEn,

        @NotBlank(message = "សូមជ្រើសរើសភេទ (MALE / FEMALE)")
        String gender,

        LocalDate dob,

        @NotBlank(message = "សូមបញ្ចូលលេខទូរស័ព្ទ")
        @Size(max = 50, message = "លេខទូរស័ព្ទមិនត្រូវលើសពី 50 តួអក្សរឡើយ")
        String phone,

        @Email(message = "ទម្រង់អ៊ីមែលមិនត្រឹមត្រូវឡើយ")
        @Size(max = 100, message = "អ៊ីមែលមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String email,

        @NotBlank(message = "សូមបញ្ចូលមុខតំណែង (Position)")
        @Size(max = 100, message = "មុខតំណែងមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String position,

        @Size(max = 100, message = "ផ្នែក/ដេប៉ាតឺម៉ង់មិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String department,

        @NotNull(message = "សូមជ្រើសរើសថ្ងៃចូលបម្រើការងារ")
        LocalDate hireDate,

        @NotBlank(message = "សូមបញ្ជាក់ស្ថានភាព (ACTIVE, INACTIVE, ON_LEAVE, RESIGNED)")
        String status,

        Long branchId
) {}
