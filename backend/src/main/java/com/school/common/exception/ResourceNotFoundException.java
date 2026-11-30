package com.school.common.exception;

import org.springframework.http.HttpStatus;

/**
 * ថ្នាក់លើកលែងនៅពេលរកមិនឃើញទិន្នន័យ (404 Not Found)
 */
public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String resourceNameKh, String identifier) {
        super(String.format("រកមិនឃើញ %s ដែលមានសម្គាល់: %s នៅក្នុងប្រព័ន្ធឡើយ", resourceNameKh, identifier), HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String messageKh) {
        super(messageKh, HttpStatus.NOT_FOUND);
    }
}
