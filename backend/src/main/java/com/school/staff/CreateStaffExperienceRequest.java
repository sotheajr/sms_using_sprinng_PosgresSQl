package com.school.staff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request សម្រាប់បន្ថែមបទពិសោធន៍ការងារ
 */
public record CreateStaffExperienceRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះអង្គភាព/សាលារៀនដែលធ្លាប់បម្រើការងារ")
        @Size(max = 255, message = "ឈ្មោះអង្គភាពមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String institutionName,

        @NotBlank(message = "សូមបញ្ចូលតួនាទី ឬមុខតំណែង")
        @Size(max = 100, message = "មុខតំណែងមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String position,

        LocalDate startDate,
        LocalDate endDate,

        @Size(max = 500, message = "ការពិពណ៌នាមិនត្រូវលើសពី 500 តួអក្សរឡើយ")
        String description
) {}
