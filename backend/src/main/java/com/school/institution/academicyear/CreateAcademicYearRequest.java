package com.school.institution.academicyear;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request សម្រាប់បង្កើតឆ្នាំសិក្សាថ្មី
 */
public record CreateAcademicYearRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះឆ្នាំសិក្សា")
        @Size(max = 100, message = "ឈ្មោះឆ្នាំសិក្សាមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String name,

        @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទចាប់ផ្តើម")
        LocalDate startDate,

        @NotNull(message = "សូមជ្រើសរើសកាលបរិច្ឆេទបញ្ចប់")
        LocalDate endDate,

        Integer isCurrent
) {}
