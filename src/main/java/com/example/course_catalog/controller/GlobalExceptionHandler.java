package com.example.course_catalog.controller;

import com.example.course_catalog.exception.NotFoundException;
import com.example.course_catalog.i18n.Messages;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Handles exceptions thrown from the HTML (Thymeleaf) controllers in one place.
 * The JSON API (@RestController classes) is handled first by RestExceptionHandler.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Messages messages;

    public GlobalExceptionHandler(Messages messages) {
        this.messages = messages;
    }

    // /courses/999 etc. -> friendly 404 page
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException ex, Model model, HttpServletRequest request) {
        log.warn("Page not found: {} {} - {}", request.getMethod(), request.getRequestURI(), messages.forLog(ex));
        model.addAttribute("message", messages.get(ex));
        return "error/not-found";
    }

    // Uploaded file is bigger than spring.servlet.multipart.max-file-size (5MB)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleFileTooLarge(HttpServletRequest request) {
        log.warn("Upload rejected (too large): {} {}", request.getMethod(), request.getRequestURI());
        RequestContextUtils.getOutputFlashMap(request)
                .put("errorMessage", messages.get("error.file.tooLarge"));
        return "redirect:/courses";
    }
}
