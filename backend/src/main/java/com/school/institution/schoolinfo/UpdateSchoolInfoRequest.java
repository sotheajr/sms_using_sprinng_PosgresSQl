package com.school.institution.schoolinfo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request សម្រាប់កែប្រែព័ត៌មានសាលារៀន
 */
public record UpdateSchoolInfoRequest(
        @NotBlank(message = "សូមបញ្ចូលឈ្មោះសាលារៀនជាភាសាខ្មែរ")
        @Size(max = 255, message = "ឈ្មោះសាលាមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameKm,

        @Size(max = 255, message = "ឈ្មោះសាលាជាភាសាអង់គ្លេសមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String nameEn,

        @Size(max = 500, message = "អាសយដ្ឋានមិនត្រូវលើសពី 500 តួអក្សរឡើយ")
        String address,

        @Size(max = 50, message = "លេខទូរស័ព្ទមិនត្រូវលើសពី 50 តួអក្សរឡើយ")
        String phone,

        @Email(message = "ទម្រង់អ៊ីមែលមិនត្រឹមត្រូវឡើយ")
        @Size(max = 100, message = "អ៊ីមែលមិនត្រូវលើសពី 100 តួអក្សរឡើយ")
        String email,

        @Size(max = 255, message = "ឈ្មោះនាយកសាលាមិនត្រូវលើសពី 255 តួអក្សរឡើយ")
        String directorName
) {}
