package com.school.common.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ទម្រង់រួមសម្រាប់ឆ្លើយតបសារកំហុស (Error Response)
 */
public class ErrorResponse {

    private boolean success = false;
    private String messageKh;
    private String errorCode;
    private int status;
    private Map<String, String> errors;
    private LocalDateTime timestamp;

    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(int status, String errorCode, String messageKh) {
        this.status = status;
        this.errorCode = errorCode;
        this.messageKh = messageKh;
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(int status, String errorCode, String messageKh, Map<String, String> errors) {
        this.status = status;
        this.errorCode = errorCode;
        this.messageKh = messageKh;
        this.errors = errors;
        this.timestamp = LocalDateTime.now();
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

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
