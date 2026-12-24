package com.example.course_catalog.exception;

/**
 * Thrown when an action breaks a business rule
 * (for example: duplicate email, deleting an instructor who still has courses).
 *
 * "field" is optional: if set, the controller can show the message
 * next to that form field (e.g. under the email input).
 */
public class BusinessRuleException extends LocalizedException {

    private final String field;

    public BusinessRuleException(String messageKey, Object... args) {
        this(null, messageKey, args);
    }

    private BusinessRuleException(String field, String messageKey, Object... args) {
        super(messageKey, args);
        this.field = field;
    }

    // e.g. BusinessRuleException.onField("email", "error.student.emailTaken")
    public static BusinessRuleException onField(String field, String messageKey, Object... args) {
        return new BusinessRuleException(field, messageKey, args);
    }

    public String getField() {
        return field;
    }
}
