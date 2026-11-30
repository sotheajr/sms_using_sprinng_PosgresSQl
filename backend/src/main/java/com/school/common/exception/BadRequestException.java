package com.school.common.exception;

import org.springframework.http.HttpStatus;

/**
 * ថ្នាក់លើកលែងនៅពេលសំណើមិនត្រឹមត្រូវ (400 Bad Request)
 */
public class BadRequestException extends AppException {

    public BadRequestException(String messageKh) {
        super(messageKh, HttpStatus.BAD_REQUEST);
    }
}
