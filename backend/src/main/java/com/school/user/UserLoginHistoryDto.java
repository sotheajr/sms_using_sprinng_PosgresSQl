package com.school.user;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញប្រវត្តិចូលប្រើប្រាស់ប្រព័ន្ធ
 */
public class UserLoginHistoryDto {

    private Long id;
    private Long userId;
    private String username;
    private String loginStatus;
    private String ipAddress;
    private String userAgent;
    private String failureReason;
    private LocalDateTime loginTime;

    public UserLoginHistoryDto() {}

    public static UserLoginHistoryDto fromEntity(UserLoginHistory history) {
        if (history == null) return null;
        UserLoginHistoryDto dto = new UserLoginHistoryDto();
        dto.setId(history.getId());
        dto.setUserId(history.getUserId());
        dto.setUsername(history.getUsername());
        dto.setLoginStatus(history.getLoginStatus());
        dto.setIpAddress(history.getIpAddress());
        dto.setUserAgent(history.getUserAgent());
        dto.setFailureReason(history.getFailureReason());
        dto.setLoginTime(history.getLoginTime());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(String loginStatus) {
        this.loginStatus = loginStatus;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }
}
