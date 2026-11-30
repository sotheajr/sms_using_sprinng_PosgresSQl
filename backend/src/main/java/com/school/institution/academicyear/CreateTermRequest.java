package com.school.institution.academicyear;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request សម្រាប់បង្កើតឆមាសសិក្សាថ្មី
 */
public record CreateTermRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះឆមាស")
        @Size(max = 100, message = "ឈ្មោះឆមាសមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String name,

        @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទចាប់ផ្តើមឆមាស")
        LocalDate startDate,

        @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទបញ្ចប់ឆមាស")
        LocalDate endDate,

        Integer termOrder
) {}
