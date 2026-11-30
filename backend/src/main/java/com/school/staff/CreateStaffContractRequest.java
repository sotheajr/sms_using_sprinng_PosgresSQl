package com.school.staff;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request សម្រាប់បង្កើតកិច្ចសន្យាការងារបុគ្គលិក
 */
public record CreateStaffContractRequest(
        @NotBlank(message = "សូមជ្រើសរើសប្រភេទកិច្ចសន្យា (FULL_TIME, PART_TIME, PROBATION, INTERNSHIP)")
        String contractType,

        @NotNull(message = "សូមជ្រើសរើសថ្ងៃចាប់ផ្តើមកិច្ចសន្យា")
        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "សូមបញ្ចូលប្រាក់បៀវត្សរ៍ (Salary)")
        @DecimalMin(value = "0.0", inclusive = false, message = "ប្រាក់បៀវត្សរ៍ត្រូវតែធំជាង 0")
        BigDecimal salary,

        @NotBlank(message = "សូមបញ្ជាក់រូបិយប័ណ្ណ (USD ឬ KHR)")
        String currency,

        String status
) {}
