package com.school.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO សម្រាប់កំណត់ពាក្យសម្ងាត់ឡើងវិញ
 */
public class ResetPasswordRequest {

    @NotBlank(message = "សូមបញ្ចូលពាក្យសម្ងាត់ថ្មី")
    @Size(min = 6, message = "ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច ៦ តួអក្សរ")
    private String newPassword;

    public ResetPasswordRequest() {}

    public ResetPasswordRequest(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
