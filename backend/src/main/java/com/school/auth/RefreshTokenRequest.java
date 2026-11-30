package com.school.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO សម្រាប់ទទួល Refresh Token ដើម្បីបន្តសុពលភាព Access Token
 */
public class RefreshTokenRequest {

    @NotBlank(message = "សូមផ្តល់ Refresh Token")
    private String refreshToken;

    public RefreshTokenRequest() {}

    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
