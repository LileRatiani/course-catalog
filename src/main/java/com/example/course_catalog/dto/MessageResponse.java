package com.example.course_catalog.dto;

/**
 * A translated status message for operations that have no other data to return,
 * e.g. {"message": "კურსი წარმატებით წაიშალა"} after a DELETE.
 */
public record MessageResponse(String message) {
}
