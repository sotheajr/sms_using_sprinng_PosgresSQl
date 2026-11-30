package com.school.common.security;

import com.school.common.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * ឧបករណ៍ផ្ទៀងផ្ទាត់គោលការណ៍ពាក្យសម្ងាត់ប្រព័ន្ធ (Password Policy Validator)
 * - ប្រវែងយ៉ាងតិច ៨ តួអក្សរ
 * - មានអក្សរធំយ៉ាងតិចមួយ (A-Z)
 * - មានអក្សរតូចយ៉ាងតិចមួយ (a-z)
 * - មានលេខយ៉ាងតិចមួយ (0-9)
 */
@Component
public class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");

    public void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new BadRequestException("ពាក្យសម្ងាត់មិនអាចទទេបានឡើយ");
        }

        if (password.length() < MIN_LENGTH) {
            throw new BadRequestException(String.format("ពាក្យសម្ងាត់ត្រូវមានយ៉ាងតិច %d តួអក្សរ", MIN_LENGTH));
        }

        if (!HAS_UPPERCASE.matcher(password).find()) {
            throw new BadRequestException("ពាក្យសម្ងាត់ត្រូវមានអក្សរធំយ៉ាងហោចណាស់មួយ (A-Z)");
        }

        if (!HAS_LOWERCASE.matcher(password).find()) {
            throw new BadRequestException("ពាក្យសម្ងាត់ត្រូវមានអក្សរតូចយ៉ាងហោចណាស់មួយ (a-z)");
        }

        if (!HAS_DIGIT.matcher(password).find()) {
            throw new BadRequestException("ពាក្យសម្ងាត់ត្រូវមានលេខយ៉ាងហោចណាស់មួយ (0-9)");
        }
    }

    public boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) return false;
        return HAS_UPPERCASE.matcher(password).find()
                && HAS_LOWERCASE.matcher(password).find()
                && HAS_DIGIT.matcher(password).find();
    }
}
