package com.fikerjadid.example.exception_handling.exception;

import java.util.List;
import java.util.Map;
import lombok.Getter;

/**
 * Base class for all validation-related exceptions. Mainly for form validation errors.
 */
@Getter
public class ValidationException extends BusinessException {

    private static final String ERROR_CODE = "VALIDATION_FAILED";
    private static final String MESSAGE_KEY = "validation.failed";

    private final List<ValidationError> validationErrors;
    public ValidationException(String message, Throwable e, List<ValidationError> validationErrors) {
        super(message, e, ERROR_CODE, MESSAGE_KEY);
        this.validationErrors = validationErrors;
    }

    /**
     * Represents a single field validation error.
     */
    @Getter
    public static class ValidationError {

        private final String field;
        private final String code;
        private final String message;
        private final String messageKey;
        private final Object[] messageArgs;
        private final Object rejectedValue;
        private final Map<String, Object> context;

        public ValidationError(String field, String code, String message, String messageKey,
            Object[] messageArgs, Object rejectedValue, Map<String, Object> context) {
            this.field = field;
            this.code = code;
            this.message = message;
            this.messageKey = messageKey;
            this.messageArgs = messageArgs;
            this.rejectedValue = rejectedValue;
            this.context = context;
        }

        public ValidationError(String field, String code, String message, Object rejectedValue) {
            this(field, code, message, null, null, rejectedValue, null);
        }

    }
}