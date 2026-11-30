package com.school.common.exception;

import org.springframework.http.HttpStatus;

/**
 * ថ្នាក់លើកលែងនៅពេលគណនីត្រូវបានចាក់សោរដោយសារព្យាយាមចូលខុសលើស ៥ ដង (423 Locked)
 */
public class AccountLockedException extends AppException {

    public AccountLockedException(String messageKh) {
        super(messageKh, HttpStatus.LOCKED);
    }
}
