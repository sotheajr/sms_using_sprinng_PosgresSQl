package com.school.staff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់បន្ថែមកម្រិតវប្បធម៌ និងការអប់រំ
 */
public record CreateStaffEducationRequest(
        @NotBlank(message = "សូមបញ្ចូលកម្រិតសញ្ញាបត្រ (Degree)")
        @Size(max = 100, message = "កម្រិតសញ្ញាបត្រមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String degree,

        @NotBlank(message = "សូមបញ្ចូលឈ្មោះគ្រឹះស្ថានអប់រំ (Institution)")
        @Size(max = 255, message = "ឈ្មោះគ្រឹះស្ថានមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String institution,

        @Size(max = 100, message = "ជំនាញឯកទេសមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String major,

        Integer graduatedYear
) {}
