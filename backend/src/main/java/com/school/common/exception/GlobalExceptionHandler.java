package com.school.common.exception;

import com.school.common.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * ថ្នាក់គ្រប់គ្រងកំហុសរួមទូទាំងប្រព័ន្ធ (Global Exception Handler)
 * ផ្តល់សារកំហុសជាភាសាខ្មែរស្របតាមទម្រង់រួម
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final com.school.developer.DeveloperService developerService;

    public GlobalExceptionHandler(com.school.developer.DeveloperService developerService) {
        this.developerService = developerService;
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex) {
        ErrorResponse response = new ErrorResponse(
            ex.getStatus().value(),
            ex.getStatus().name(),
            ex.getMessage()
        );
        return new ResponseEntity<>(response, ex.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ErrorResponse response = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "VALIDATION_ERROR",
            "ទិន្នន័យដែលបានបញ្ចូលមិនត្រឹមត្រូវតាមលក្ខខណ្ឌកំណត់ឡើយ",
            errors
        );
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        ErrorResponse response = new ErrorResponse(
            HttpStatus.UNAUTHORIZED.value(),
            "BAD_CREDENTIALS",
            "ឈ្មោះអ្នកប្រើប្រាស់ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវឡើយ"
        );
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLockedException(LockedException ex) {
        ErrorResponse response = new ErrorResponse(
            HttpStatus.LOCKED.value(),
            "ACCOUNT_LOCKED",
            "គណនីរបស់អ្នកត្រូវបានចាក់សោរបណ្តោះអាសន្ន ដោយសារបញ្ចូលពាក្យសម្ងាត់ខុស ៥ ដង។ សូមទាក់ទងអ្នកគ្រប់គ្រងប្រព័ន្ធ"
        );
        return new ResponseEntity<>(response, HttpStatus.LOCKED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        ErrorResponse response = new ErrorResponse(
            HttpStatus.FORBIDDEN.value(),
            "ACCESS_DENIED",
            "លោកអ្នកពុំមានសិទ្ធិអនុវត្តប្រតិបត្តិការនេះក្នុងប្រព័ន្ធឡើយ"
        );
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        try {
            String uri = request != null ? request.getRequestURI() : null;
            String method = request != null ? request.getMethod() : null;
            String ip = request != null ? request.getRemoteAddr() : null;
            String username = request != null && request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "ANONYMOUS";
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            ex.printStackTrace(pw);
            developerService.recordError(ex.getClass().getSimpleName(), ex.getMessage(), sw.toString(), uri, method, username, ip);
        } catch (Exception ignored) {}

        ErrorResponse response = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "INTERNAL_SERVER_ERROR",
            "មានបញ្ហាបច្ចេកទេសកើតឡើងក្នុងម៉ាស៊ីនបម្រើការ សូមព្យាយាមម្តងទៀត ឬទាក់ទងផ្នែកបច្ចេកវិទ្យា: " + ex.getMessage()
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
