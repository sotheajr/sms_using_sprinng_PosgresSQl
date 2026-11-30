package com.school.institution.level;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់បង្កើតថ្នាក់រៀនថ្មី
 */
public record CreateGradeRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះថ្នាក់រៀនជាភាសាខ្មែរ")
        @Size(max = 255, message = "ឈ្មោះថ្នាក់រៀនមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameKm,

        @NotNull(message = "សូមបញ្ជាក់លេខរៀងលំដាប់លំដោយ (Sort Order)")
        Integer sortOrder,

        Long nextGradeId
) {}
