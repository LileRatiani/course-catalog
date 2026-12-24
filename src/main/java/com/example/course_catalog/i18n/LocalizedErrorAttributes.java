package com.example.course_catalog.i18n;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/**
 * Some errors never reach a controller, so RestExceptionHandler cannot see them:
 * 401 from Spring Security (no / wrong login), 404 for unknown URLs, 405 wrong method...
 * Spring Boot answers those from its /error endpoint using these attributes.
 * Here the "error" and "message" values are translated like all our other errors,
 * and stack traces are removed.
 */
@Component
public class LocalizedErrorAttributes extends DefaultErrorAttributes {

    private final Messages messages;

    public LocalizedErrorAttributes(Messages messages) {
        this.messages = messages;
    }

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(webRequest, options);
        // Internal details are for the log file, never for clients (devtools would include them)
        attributes.remove("trace");
        attributes.remove("exception");
        if (attributes.get("status") instanceof Integer status) {
            attributes.put("error", messages.statusText(status));
            String message = messages.getOrNull("error.http." + status);
            attributes.put("message", message != null ? message : messages.get("error.request.rejected"));
        }
        return attributes;
    }
}
