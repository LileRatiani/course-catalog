package com.example.course_catalog.controller;

import com.example.course_catalog.config.OpenApiConfig;
import com.example.course_catalog.dto.CourseResponse;
import com.example.course_catalog.dto.StudentForm;
import com.example.course_catalog.dto.MessageResponse;
import com.example.course_catalog.dto.StudentResponse;
import com.example.course_catalog.entity.Student;
import com.example.course_catalog.i18n.Messages;
import com.example.course_catalog.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * JSON REST API for students (same StudentService as the HTML pages).
 */
@RestController
@RequestMapping(value = "/api/students", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Students", description = "People who enroll in courses")
public class StudentRestController {

    private final StudentService studentService;
    private final Messages messages;

    public StudentRestController(StudentService studentService, Messages messages) {
        this.studentService = studentService;
        this.messages = messages;
    }

    // GET /api/students
    @Operation(summary = "List all students", description = "Sorted by last name, then first name.")
    @GetMapping
    public List<StudentResponse> list() {
        return studentService.findAll().stream().map(StudentResponse::from).toList();
    }

    // GET /api/students/4
    @Operation(summary = "Get a student by id", description = "404 if the student does not exist.")
    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) {
        return StudentResponse.from(studentService.findById(id));
    }

    // GET /api/students/4/courses
    @Operation(summary = "List the courses a student is enrolled in")
    @GetMapping("/{id}/courses")
    public List<CourseResponse> courses(@PathVariable Long id) {
        return studentService.findCoursesOf(id).stream().map(CourseResponse::from).toList();
    }

    // POST /api/students -> 201 Created + Location header
    @Operation(summary = "Create a student",
            description = "400 if a field is invalid, 409 if the email is already used.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentForm form) {
        Student created = studentService.create(form);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(StudentResponse.from(created));
    }

    // PUT /api/students/4
    @Operation(summary = "Update a student",
            description = "400 if a field is invalid, 404 if not found, 409 if the email is already used.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentForm form) {
        return StudentResponse.from(studentService.update(id, form));
    }

    // DELETE /api/students/4 -> 200 + translated confirmation (also removes their enrollments)
    @Operation(summary = "Delete a student",
            description = "Also removes the student from all courses. 404 if not found.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        studentService.delete(id);
        return new MessageResponse(messages.get("status.student.deleted", id));
    }
}
