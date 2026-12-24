package com.example.course_catalog.controller;

import com.example.course_catalog.config.OpenApiConfig;
import com.example.course_catalog.dto.ApiError;
import com.example.course_catalog.dto.CourseForm;
import com.example.course_catalog.dto.CourseResponse;
import com.example.course_catalog.dto.MessageResponse;
import com.example.course_catalog.dto.PageResponse;
import com.example.course_catalog.entity.Course;
import com.example.course_catalog.entity.Level;
import com.example.course_catalog.i18n.Messages;
import com.example.course_catalog.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;

/**
 * JSON REST API for courses.
 * @RestController = @Controller + @ResponseBody: return values are converted to JSON
 * instead of being treated as template names.
 * Errors are turned into JSON by RestExceptionHandler.
 */
@RestController
@RequestMapping(value = "/api/courses", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Courses", description = "Course catalog with search, paging and enrollments")
public class CourseRestController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("title", "price", "durationHours", "createdAt");

    private final CourseService courseService;
    private final Messages messages;

    // Same service as the HTML CourseController: no business logic is duplicated
    public CourseRestController(CourseService courseService, Messages messages) {
        this.courseService = courseService;
        this.messages = messages;
    }

    // GET /api/courses?search=java&level=BEGINNER&page=0&size=5&sort=price,desc
    @Operation(summary = "Search courses",
            description = "Filter by title text and level, with paging. Sortable by title, price, durationHours, createdAt.")
    @GetMapping
    public PageResponse<CourseResponse> list(
            @Parameter(description = "Part of the course title") @RequestParam(defaultValue = "") String search,
            @Parameter(description = "Only courses of this level") @RequestParam(required = false) Level level,
            @ParameterObject @PageableDefault(size = 5, sort = "title") Pageable pageable) {
        return PageResponse.from(
                courseService.search(search, level, onlyAllowedSorting(pageable)),
                CourseResponse::from);
    }

    // GET /api/courses/3
    @Operation(summary = "Get a course by id")
    @ApiResponse(responseCode = "200", description = "Course found")
    @ApiResponse(responseCode = "404", description = "Course not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/{id}")
    public CourseResponse get(@PathVariable Long id) {
        return CourseResponse.from(courseService.findById(id));
    }

    // POST /api/courses   (JSON body) -> 201 Created + Location header
    @Operation(summary = "Create a course", security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @ApiResponse(responseCode = "201", description = "Course created")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Not logged in", content = @Content)
    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseForm form) {
        Course created = courseService.create(form, null);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(CourseResponse.from(created));
    }

    // PUT /api/courses/3   (JSON body) -> replaces the course data, 200 OK
    @Operation(summary = "Update a course", security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @ApiResponse(responseCode = "200", description = "Course updated")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Not logged in", content = @Content)
    @ApiResponse(responseCode = "404", description = "Course or instructor not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseForm form) {
        return CourseResponse.from(courseService.update(id, form, null));
    }

    // DELETE /api/courses/3 -> 200 + translated confirmation message
    @Operation(summary = "Delete a course", security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @ApiResponse(responseCode = "200", description = "Course deleted")
    @ApiResponse(responseCode = "401", description = "Not logged in", content = @Content)
    @ApiResponse(responseCode = "404", description = "Course not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        courseService.delete(id);
        return new MessageResponse(messages.get("status.course.deleted", id));
    }

    // POST /api/courses/3/students/7 -> enroll student 7 in course 3
    @Operation(summary = "Enroll a student in a course", security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @ApiResponse(responseCode = "200", description = "Student enrolled")
    @ApiResponse(responseCode = "401", description = "Not logged in", content = @Content)
    @ApiResponse(responseCode = "404", description = "Course or student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Student is already enrolled",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @PostMapping("/{id}/students/{studentId}")
    public CourseResponse enroll(@PathVariable Long id, @PathVariable Long studentId) {
        courseService.enroll(id, studentId);
        return CourseResponse.from(courseService.findById(id));
    }

    // DELETE /api/courses/3/students/7 -> remove student 7 from course 3
    @Operation(summary = "Remove a student from a course", security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @ApiResponse(responseCode = "200", description = "Student removed")
    @ApiResponse(responseCode = "401", description = "Not logged in", content = @Content)
    @ApiResponse(responseCode = "404", description = "Course or student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Student is not enrolled",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{id}/students/{studentId}")
    public MessageResponse unenroll(@PathVariable Long id, @PathVariable Long studentId) {
        courseService.unenroll(id, studentId);
        return new MessageResponse(messages.get("status.enrollment.removed", studentId, id));
    }

    private Pageable onlyAllowedSorting(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("title"));
            }
        }
        return pageable;
    }
}
