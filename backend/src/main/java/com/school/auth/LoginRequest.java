package com.school.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO សម្រាប់ទទួលទិន្នន័យចូលប្រព័ន្ធ
 */
public class LoginRequest {

    @NotBlank(message = "សូមបញ្ចូលឈ្មោះអ្នកប្រើប្រាស់ (Username)")
    private String username;

    @NotBlank(message = "សូមបញ្ចូលពាក្យសម្ងាត់ (Password)")
    private String password;

    public LoginRequest() {}

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
