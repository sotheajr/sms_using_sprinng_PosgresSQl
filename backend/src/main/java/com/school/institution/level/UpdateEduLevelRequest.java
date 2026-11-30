package com.school.institution.level;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់កែប្រែកម្រិតសិក្សា
 */
public record UpdateEduLevelRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះកម្រិតសិក្សាជាភាសាខ្មែរ")
        @Size(max = 255, message = "ឈ្មោះកម្រិតសិក្សាមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameKm,

        @Size(max = 255, message = "ឈ្មោះកម្រិតសិក្សាជាភាសាអង់គ្លេសមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameEn,

        @NotNull(message = "សូមបញ្ជាក់លេខរៀងលំដាប់លំដោយ (Sort Order)")
        Integer sortOrder
) {}
