package com.example.course_catalog.controller;

import com.example.course_catalog.dto.ApiError;
import com.example.course_catalog.exception.BusinessRuleException;
import com.example.course_catalog.exception.NotFoundException;
import com.example.course_catalog.i18n.Messages;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized error handling for the REST API: every exception thrown from a
 * @RestController becomes a JSON ApiError with a matching HTTP status code.
 * "error" and "message" are in the language of the request (see LocaleConfig);
 * the log file always gets the English text.
 *
 * annotations = RestController.class -> only applies to the JSON controllers;
 * the HTML pages keep using GlobalExceptionHandler (which renders templates).
 * HIGHEST_PRECEDENCE -> checked before GlobalExceptionHandler for REST controllers.
 */
@RestControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    private final Messages messages;

    public RestExceptionHandler(Messages messages) {
        this.messages = messages;
    }

    // @Valid @RequestBody failed -> 400 with one message per field
    // (the field messages are already translated by the validator, see messages*.properties)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        log.warn("Validation failed: {} {} - invalid fields {}",
                request.getMethod(), request.getRequestURI(), fieldErrors.keySet());
        return build(HttpStatus.BAD_REQUEST, messages.get("error.validation"), request, fieldErrors);
    }

    // /api/courses/999 -> 404
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        log.warn("Not found: {} {} - {}", request.getMethod(), request.getRequestURI(), messages.forLog(ex));
        return build(HttpStatus.NOT_FOUND, messages.get(ex), request, null);
    }

    // Business rule broken (duplicate email, already enrolled, ...) -> 409 Conflict
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        log.warn("Business rule violated: {} {} - {}", request.getMethod(), request.getRequestURI(), messages.forLog(ex));
        String message = messages.get(ex);
        Map<String, String> fieldErrors = ex.getField() == null ? null : Map.of(ex.getField(), message);
        return build(HttpStatus.CONFLICT, message, request, fieldErrors);
    }

    // Body is not valid JSON, or e.g. "level": "EXPERT" is not a Level value -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Unreadable request body: {} {}", request.getMethod(), request.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, messages.get("error.body.unreadable"), request, null);
    }

    // /api/courses/abc or ?level=EXPERT -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Invalid parameter: {} {} - '{}' for {}",
                request.getMethod(), request.getRequestURI(), ex.getValue(), ex.getName());
        String message = messages.get("error.parameter.invalid", String.valueOf(ex.getValue()), ex.getName());
        return build(HttpStatus.BAD_REQUEST, message, request, null);
    }

    // A database constraint (unique, foreign key, ...) rejected the change -> 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation: {} {} - {}",
                request.getMethod(), request.getRequestURI(), ex.getMostSpecificCause().getClass().getSimpleName());
        return build(HttpStatus.CONFLICT, messages.get("error.dataConflict"), request, null);
    }

    // Anything else. Spring's own web exceptions (missing parameter, unsupported
    // content type, ...) already know their status code; the rest is a 500.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            log.warn("Request rejected with {}: {} {} - {}",
                    status.value(), request.getMethod(), request.getRequestURI(), ex.getClass().getSimpleName());
            return build(status, statusMessage(status), request, null);
        }
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, messages.get("error.unexpected"), request, null);
    }

    // "error.http.415" etc. if we have a translation for that status, otherwise a general text
    private String statusMessage(HttpStatusCode status) {
        String message = messages.getOrNull("error.http." + status.value());
        return message != null ? message : messages.get("error.request.rejected");
    }

    private ResponseEntity<ApiError> build(HttpStatusCode status, String message,
                                           HttpServletRequest request, Map<String, String> fieldErrors) {
        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                messages.statusText(status.value()),
                message,
                request.getRequestURI(),
                fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
