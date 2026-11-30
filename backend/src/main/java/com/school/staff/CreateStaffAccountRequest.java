package com.school.staff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់បង្កើតគណនីចូលប្រើប្រព័ន្ធ (SYS_USER) ជូនបុគ្គលិក/គ្រូ
 */
public record CreateStaffAccountRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះគណនី (Username)")
        @Size(min = 3, max = 50, message = "ឈ្មោះគណនីត្រូវមានប្រវែងពី 3 ដល់ 50 តួអក្សរ")
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "ឈ្មោះគណនីអាចផ្ទុកតែអក្សរឡាតាំង លេខ សញ្ញាចុច (.) ត្រេក្រោម (_) ឬសហសញ្ញា (-) ប៉ុណ្ណោះ")
        String username,

        @NotBlank(message = "សូមបញ្ចូលពាក្យសម្ងាត់ (Password)")
        @Size(min = 6, max = 100, message = "ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច 6 តួអក្សរ")
        String password,

        @NotBlank(message = "សូមជ្រើសរើសតួនាទី (Role) ដូចជា TEACHER, HR_OFFICER...")
        String roleCode
) {}
