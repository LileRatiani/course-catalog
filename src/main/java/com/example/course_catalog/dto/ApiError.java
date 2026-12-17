package com.example.course_catalog.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * The JSON body every REST error uses, for example:
 * {
 *   "timestamp": "2026-12-16T17:30:00Z",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Course with id 99 was not found",
 *   "path": "/api/courses/99"
 * }
 * "fieldErrors" is only present for validation errors (field name -> message).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
