package com.example.course_catalog.dto;

import com.example.course_catalog.entity.Course;
import com.example.course_catalog.entity.Level;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Data the user submits in the course form.
 * The syllabus FILE is not here: the controller receives it separately
 * with @RequestParam("syllabus") MultipartFile.
 */
public class CourseForm {

    // {key} -> text from messages*.properties in the language of the request
    @NotBlank(message = "{validation.title.required}")
    @Size(min = 3, max = 100, message = "{validation.title.size}")
    private String title;

    @Size(max = 2000, message = "{validation.description.size}")
    private String description;

    @NotNull(message = "{validation.level.required}")
    private Level level;

    @NotNull(message = "{validation.price.required}")
    @DecimalMin(value = "0.00", message = "{validation.price.negative}")
    @Digits(integer = 8, fraction = 2, message = "{validation.price.digits}")
    private BigDecimal price;

    @NotNull(message = "{validation.duration.required}")
    @Min(value = 1, message = "{validation.duration.min}")
    @Max(value = 1000, message = "{validation.duration.max}")
    private Integer durationHours;

    // The form sends only the instructor's ID (selected from a dropdown)
    @NotNull(message = "{validation.instructor.required}")
    private Long instructorId;

    public CourseForm() {
    }

    public static CourseForm fromEntity(Course course) {
        CourseForm form = new CourseForm();
        form.setTitle(course.getTitle());
        form.setDescription(course.getDescription());
        form.setLevel(course.getLevel());
        form.setPrice(course.getPrice());
        form.setDurationHours(course.getDurationHours());
        form.setInstructorId(course.getInstructor().getId());
        return form;
    }

    // ---------- Getters and setters ----------

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Integer durationHours) {
        this.durationHours = durationHours;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }
}