package com.example.course_catalog.dto;

import com.example.course_catalog.entity.Student;

/**
 * What the REST API returns for a student (the courses list is a separate endpoint).
 */
public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getEmail()
        );
    }
}
