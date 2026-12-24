package com.example.course_catalog.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Writes Spring Security's events to the log (logger name "SECURITY").
 * Only usernames and request paths are logged - never passwords or Authorization headers.
 */
@Component
public class SecurityEventLogger {

    private static final Logger log = LoggerFactory.getLogger("SECURITY");

    // HTTP Basic logs in on every request, so successes are DEBUG to keep the log readable
    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        log.debug("Login succeeded: user='{}'", event.getAuthentication().getName());
    }

    // Wrong password, unknown user, ...
    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Login failed: user='{}', reason={}",
                event.getAuthentication().getName(), event.getException().getClass().getSimpleName());
    }

    // e.g. POST /api/courses without logging in
    @EventListener
    public void onAccessDenied(AuthorizationDeniedEvent<?> event) {
        Authentication authentication = event.getAuthentication().get();
        String user = authentication == null || authentication instanceof AnonymousAuthenticationToken
                ? "anonymous" : authentication.getName();
        if (event.getSource() instanceof HttpServletRequest request) {
            log.warn("Access denied: {} {} for user='{}'", request.getMethod(), request.getRequestURI(), user);
        } else {
            log.warn("Access denied for user='{}'", user);
        }
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("Logout: user='{}'", event.getAuthentication().getName());
    }
}
