package com.fikerjadid.example.exception_handling.handler;

import com.fikerjadid.example.exception_handling.exception.BusinessException;
import com.fikerjadid.example.exception_handling.exception.EntityNotFoundException;
import com.fikerjadid.example.exception_handling.exception.ExternalServiceException;
import com.fikerjadid.example.exception_handling.exception.ValidationException;
import com.fikerjadid.example.exception_handling.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * Global exception handler for the entire application.
 * Converts all exceptions to structured ErrorResponse objects.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    // ========================================
    // Application-Specific Exceptions
    // ========================================

    /**
     * Handles business logic exceptions
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request, Locale locale) {
        
        log.warn("Business exception: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#BusinessError")
                .message(ex.getMessage())
                .messageKey(ex.getMessageKey())
                .messageArgs(ex.getMessageArgs())
                .errorCode(ex.getErrorCode())
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles entity not found exceptions
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(
            EntityNotFoundException ex, HttpServletRequest request, Locale locale) {
        
        log.warn("Entity not found: {}", ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#EntityNotFound")
                .message(ex.getMessage())
                .messageKey(ex.getMessageKey())
                .messageArgs(ex.getMessageArgs())
                .errorCode(ex.getErrorCode())
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.NOT_FOUND.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handles validation exceptions
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex, HttpServletRequest request, Locale locale) {
        
        log.warn("Validation exception: {}", ex.getMessage());
        
        List<ErrorResponse.ValidationError> validationErrors = null;
        if (ex.getValidationErrors() != null) {
            validationErrors = ex.getValidationErrors().stream()
                    .map(this::mapToErrorResponseValidationError)
                    .collect(Collectors.toList());
        }
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#ValidationError")
                .message(ex.getMessage())
                .messageKey(ex.getMessageKey())
                .messageArgs(ex.getMessageArgs())
                .errorCode(ex.getErrorCode())
                .validationErrors(validationErrors)
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // ========================================
    // External Service Exceptions
    // ========================================

    /**
     * Handles external service exceptions (generic)
     */
    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorResponse> handleExternalServiceException(
            ExternalServiceException ex, HttpServletRequest request, Locale locale) {
        
        log.error("External service error [{}]: {}", ex.getServiceName(), ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#ExternalServiceError")
                .message("External service temporarily unavailable")
                .messageKey("error.external.service.unavailable")
                .messageArgs(new Object[]{ex.getServiceName()})
                .errorCode("EXTERNAL_SERVICE_ERROR")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.SERVICE_UNAVAILABLE.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }

    // ========================================
    // Spring Framework Validation Exceptions
    // ========================================

    /**
     * Handles @Valid annotation validation failures
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            Exception ex, HttpServletRequest request, Locale locale) {
        
        log.warn("Validation error: {}", ex.getMessage());
        
        List<FieldError> springFieldErrors;
        if (ex instanceof MethodArgumentNotValidException methodEx) {
            springFieldErrors = methodEx.getBindingResult().getFieldErrors();
        } else {
            springFieldErrors = ((BindException) ex).getBindingResult().getFieldErrors();
        }
        
        List<ErrorResponse.ValidationError> validationErrors = springFieldErrors.stream()
                .map(this::mapSpringFieldErrorToValidationError)
                .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#ValidationError")
                .message("Request validation failed")
                .messageKey("error.request.validation.failed")
                .errorCode("VALIDATION_FAILED")
                .validationErrors(validationErrors)
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // ========================================
    // Database Exceptions
    // ========================================

    /**
     * Handles database constraint violations (unique, foreign key, etc.)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request, Locale locale) {
        
        log.warn("Data integrity violation: {}", ex.getMessage());
        
        String message = "Data integrity constraint violation";
        String messageKey = "error.data.integrity.violation";
        
        if (ex instanceof DuplicateKeyException) {
            message = "Duplicate entry - record already exists";
            messageKey = "error.duplicate.entry";
        }
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#DataIntegrityError")
                .message(message)
                .messageKey(messageKey)
                .errorCode("DATA_INTEGRITY_VIOLATION")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.CONFLICT.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    // ========================================
    // HTTP/Request Exceptions
    // ========================================

    /**
     * Handles malformed JSON requests
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request, Locale locale) {

        log.warn("Malformed request body: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#MalformedRequestError")
                .message("Malformed request body")
                .messageKey("error.request.malformed")
                .errorCode("MALFORMED_REQUEST")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles missing required request parameters
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex, HttpServletRequest request, Locale locale) {

        log.warn("Missing request parameter: {}", ex.getParameterName());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#MissingParameterError")
                .message("Required parameter is missing: " + ex.getParameterName())
                .messageKey("error.parameter.missing")
                .messageArgs(new Object[]{ex.getParameterName()})
                .errorCode("MISSING_PARAMETER")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles method argument type mismatch (e.g., passing string where number expected)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request, Locale locale) {

        log.warn("Method argument type mismatch: {} for parameter {}", ex.getValue(), ex.getName());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#TypeMismatchError")
                .message("Invalid parameter type for: " + ex.getName())
                .messageKey("error.parameter.type.mismatch")
                .messageArgs(new Object[]{ex.getName(), ex.getRequiredType().getSimpleName()})
                .errorCode("TYPE_MISMATCH")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles unsupported HTTP methods
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request, Locale locale) {

        log.warn("HTTP method not supported: {} for {}", ex.getMethod(), request.getRequestURI());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#MethodNotSupportedError")
                .message("HTTP method not supported: " + ex.getMethod())
                .messageKey("error.method.not.supported")
                .messageArgs(new Object[]{ex.getMethod()})
                .errorCode("METHOD_NOT_SUPPORTED")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.METHOD_NOT_ALLOWED.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(errorResponse);
    }

    /**
     * Handles 404 - No handler found
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
            NoHandlerFoundException ex, HttpServletRequest request, Locale locale) {

        log.warn("No handler found for {} {}", ex.getHttpMethod(), ex.getRequestURL());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#NotFoundError")
                .message("Resource not found")
                .messageKey("error.resource.not.found")
                .errorCode("RESOURCE_NOT_FOUND")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.NOT_FOUND.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // ========================================
    // Generic Exception Handler (Fallback)
    // ========================================

    /**
     * Handles all other uncaught exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request, Locale locale) {
        
        log.error("Unexpected exception: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .type("com.fikerjadid.example.exception_handling#InternalServerError")
                .message("An unexpected error occurred")
                .messageKey("error.internal.server")
                .errorCode("INTERNAL_SERVER_ERROR")
                .requestPath(request.getRequestURI())
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    // ========================================
    // Helper Methods
    // ========================================

    private ErrorResponse.ValidationError mapToErrorResponseValidationError(
            ValidationException.ValidationError validationError) {
        return ErrorResponse.ValidationError.builder()
                .field(validationError.getField())
                .code(validationError.getCode())
                .message(validationError.getMessage())
                .messageKey(validationError.getMessageKey())
                .messageArgs(validationError.getMessageArgs())
                .rejectedValue(validationError.getRejectedValue())
                .context(validationError.getContext())
                .build();
    }

    private ErrorResponse.ValidationError mapSpringFieldErrorToValidationError(FieldError fieldError) {
        return ErrorResponse.ValidationError.builder()
                .field(fieldError.getField())
                .code(fieldError.getCode())
                .message(fieldError.getDefaultMessage())
                .messageKey("validation." + fieldError.getCode())
                .messageArgs(fieldError.getArguments())
                .rejectedValue(fieldError.getRejectedValue())
                .build();
    }
}