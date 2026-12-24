package com.example.course_catalog.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Logs one line per API request: method, path, status, duration and user, e.g.
 *   POST /api/courses -> 201 (35 ms)
 * It also puts the username into the MDC ("user"), so every log line written while
 * handling the request (services, exception handlers) shows who made it.
 *
 * Added inside the Spring Security chain (see SecurityConfig) so the user is already known.
 * Headers and bodies are never logged (they may contain passwords).
 */
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger("REQUEST");
    public static final String MDC_USER = "user";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Only the JSON API; static files, Swagger assets and HTML pages would just add noise
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        MDC.put(MDC_USER, currentUser());
        try {
            filterChain.doFilter(request, response);
        } finally {
            long millis = System.currentTimeMillis() - start;
            int status = response.getStatus();
            if (status >= 500) {
                log.error("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), status, millis);
            } else if (status >= 400) {
                log.warn("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), status, millis);
            } else {
                log.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), status, millis);
            }
            MDC.remove(MDC_USER);
        }
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        return authentication.getName();
    }
}
