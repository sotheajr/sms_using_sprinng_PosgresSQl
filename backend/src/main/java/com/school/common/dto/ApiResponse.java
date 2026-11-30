package com.school.common.dto;

import java.time.LocalDateTime;

/**
 * ទម្រង់រួមសម្រាប់ឆ្លើយតបចេញពី API (Unified API Response)
 */
public class ApiResponse<T> {

    private boolean success;
    private String messageKh;
    private T data;
    private LocalDateTime timestamp;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponse(boolean success, String messageKh, T data) {
        this.success = success;
        this.messageKh = messageKh;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> ApiResponse<T> ok(String messageKh, T data) {
        return new ApiResponse<>(true, messageKh, data);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "ប្រតិបត្តិការជោគជ័យ", data);
    }

    public static <T> ApiResponse<T> fail(String messageKh) {
        return new ApiResponse<>(false, messageKh, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessageKh() {
        return messageKh;
    }

    public void setMessageKh(String messageKh) {
        this.messageKh = messageKh;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
