package com.example.course_catalog.i18n;

import com.example.course_catalog.exception.LocalizedException;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;

/**
 * Small wrapper around Spring's MessageSource (messages*.properties).
 *  - get(...)       -> text in the language of the current request (LocaleContextHolder)
 *  - forLog(...)    -> always English, so the log file stays in one language
 */
@Component
public class Messages {

    private final MessageSource messageSource;

    public Messages(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String get(String key, Object... args) {
        return resolve(key, args, LocaleContextHolder.getLocale());
    }

    public String get(LocalizedException ex) {
        return get(ex.getMessageKey(), ex.getArgs());
    }

    public String forLog(String key, Object... args) {
        return resolve(key, args, Locale.ENGLISH);
    }

    public String forLog(LocalizedException ex) {
        return forLog(ex.getMessageKey(), ex.getArgs());
    }

    // Returns null if the key does not exist (lets callers choose their own fallback)
    public String getOrNull(String key) {
        return messageSource.getMessage(key, null, null, LocaleContextHolder.getLocale());
    }

    // Translated reason phrase for an HTTP status ("Not Found" / "ვერ მოიძებნა");
    // the standard English phrase if there is no translation for that status
    public String statusText(int status) {
        String translated = getOrNull("http.status." + status);
        if (translated != null) {
            return translated;
        }
        HttpStatus known = HttpStatus.resolve(status);
        return known != null ? known.getReasonPhrase() : "Error";
    }

    private String resolve(String key, Object[] args, Locale locale) {
        // MessageFormat would print id 1234 as "1,234", so numbers are passed as plain text
        Object[] safeArgs = args == null ? null : Arrays.stream(args)
                .map(arg -> arg instanceof Number ? arg.toString() : arg)
                .toArray();
        // Unknown key -> the key itself instead of an exception inside error handling
        return messageSource.getMessage(key, safeArgs, key, locale);
    }
}
