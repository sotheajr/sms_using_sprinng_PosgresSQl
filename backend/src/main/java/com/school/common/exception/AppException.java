package com.school.common.exception;

import org.springframework.http.HttpStatus;

/**
 * ថ្នាក់លើកលែងគោលសម្រាប់បញ្ហាទូទៅក្នុងប្រព័ន្ធ
 */
public class AppException extends RuntimeException {

    private final HttpStatus status;

    public AppException(String messageKh) {
        super(messageKh);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public AppException(String messageKh, HttpStatus status) {
        super(messageKh);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
