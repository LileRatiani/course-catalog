package com.example.course_catalog.controller;

import com.example.course_catalog.config.OpenApiConfig;
import com.example.course_catalog.dto.CourseResponse;
import com.example.course_catalog.dto.InstructorForm;
import com.example.course_catalog.dto.InstructorResponse;
import com.example.course_catalog.dto.MessageResponse;
import com.example.course_catalog.entity.Instructor;
import com.example.course_catalog.i18n.Messages;
import com.example.course_catalog.service.InstructorService;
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
 * JSON REST API for instructors (same InstructorService as the HTML pages).
 */
@RestController
@RequestMapping(value = "/api/instructors", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Instructors", description = "People who teach courses")
public class InstructorRestController {

    private final InstructorService instructorService;
    private final Messages messages;

    public InstructorRestController(InstructorService instructorService, Messages messages) {
        this.instructorService = instructorService;
        this.messages = messages;
    }

    // GET /api/instructors
    @Operation(summary = "List all instructors", description = "Sorted by last name.")
    @GetMapping
    public List<InstructorResponse> list() {
        return instructorService.findAll().stream().map(InstructorResponse::from).toList();
    }

    // GET /api/instructors/2
    @Operation(summary = "Get an instructor by id", description = "404 if the instructor does not exist.")
    @GetMapping("/{id}")
    public InstructorResponse get(@PathVariable Long id) {
        return InstructorResponse.from(instructorService.findById(id));
    }

    // GET /api/instructors/2/courses
    @Operation(summary = "List the courses an instructor teaches")
    @GetMapping("/{id}/courses")
    public List<CourseResponse> courses(@PathVariable Long id) {
        return instructorService.findCoursesOf(id).stream().map(CourseResponse::from).toList();
    }

    // POST /api/instructors -> 201 Created + Location header
    @Operation(summary = "Create an instructor",
            description = "400 if a field is invalid, 409 if the email is already used.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @PostMapping
    public ResponseEntity<InstructorResponse> create(@Valid @RequestBody InstructorForm form) {
        Instructor created = instructorService.create(form);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(InstructorResponse.from(created));
    }

    // PUT /api/instructors/2
    @Operation(summary = "Update an instructor",
            description = "400 if a field is invalid, 404 if not found, 409 if the email is already used.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @PutMapping("/{id}")
    public InstructorResponse update(@PathVariable Long id, @Valid @RequestBody InstructorForm form) {
        return InstructorResponse.from(instructorService.update(id, form));
    }

    // DELETE /api/instructors/2 -> 200 + translated confirmation message
    @Operation(summary = "Delete an instructor",
            description = "404 if not found, 409 if the instructor still teaches courses.",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        instructorService.delete(id);
        return new MessageResponse(messages.get("status.instructor.deleted", id));
    }
}
