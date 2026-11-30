package com.school.institution.branch;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់កែប្រែព័ត៌មានសាខា
 */
public record UpdateBranchRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះសាខាជាភាសាខ្មែរ")
        @Size(max = 255, message = "ឈ្មោះសាខាមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameKm,

        @Size(max = 255, message = "ឈ្មោះសាខាជាភាសាអង់គ្លេសមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameEn,

        @NotBlank(message = "សូមបញ្ចូលកូដសម្គាល់សាខា")
        @Size(max = 50, message = "កូដសាខាមិនត្រូវលើសពី 50 តួអក្សរឡើយ")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "កូដសាខាត្រូវតែជាអក្សរឡាតាំង លេខ សហសញ្ញា (-) ឬត្រេក្រោម (_) ប៉ុណ្ណោះ")
        String code,

        @Size(max = 500, message = "អាសយដ្ឋានមិនត្រូវលើសពី 500 តួអក្សរឡើយ")
        String address,

        @Size(max = 50, message = "លេខទូរស័ព្ទមិនត្រូវលើសពី 50 តួអក្សរឡើយ")
        String phone,

        @Email(message = "ទម្រង់អ៊ីមែលមិនត្រឹមត្រូវឡើយ")
        @Size(max = 100, message = "អ៊ីមែលមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String email,

        Integer isActive,
        Integer isMain
) {}
