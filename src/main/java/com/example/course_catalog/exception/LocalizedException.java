package com.example.course_catalog.exception;

/**
 * Base class for our own exceptions. Instead of a fixed English text it carries a
 * message KEY from messages*.properties plus the values for its {0}, {1}... placeholders,
 * so the text can be shown in the language of each request.
 */
public abstract class LocalizedException extends RuntimeException {

    private final String messageKey;
    private final Object[] args;

    protected LocalizedException(String messageKey, Object... args) {
        super(messageKey);
        this.messageKey = messageKey;
        this.args = args;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getArgs() {
        return args;
    }
}
