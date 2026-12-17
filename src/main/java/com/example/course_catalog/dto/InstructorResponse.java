package com.example.course_catalog.dto;

import com.example.course_catalog.entity.Instructor;

/**
 * What the REST API returns for an instructor (the courses list is a separate endpoint).
 */
public record InstructorResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String bio
) {
    public static InstructorResponse from(Instructor instructor) {
        return new InstructorResponse(
                instructor.getId(),
                instructor.getFirstName(),
                instructor.getLastName(),
                instructor.getFullName(),
                instructor.getEmail(),
                instructor.getBio()
        );
    }
}
