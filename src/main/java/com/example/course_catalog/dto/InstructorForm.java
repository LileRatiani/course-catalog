package com.example.course_catalog.dto;

import com.example.course_catalog.entity.Instructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data the user submits in the instructor form.
 * Validation annotations are checked when the controller uses @Valid.
 */
public class InstructorForm {

    // {key} -> text from messages*.properties in the language of the request
    @NotBlank(message = "{validation.firstName.required}")
    @Size(max = 50, message = "{validation.firstName.size}")
    private String firstName;

    @NotBlank(message = "{validation.lastName.required}")
    @Size(max = 50, message = "{validation.lastName.size}")
    private String lastName;

    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 100, message = "{validation.email.size}")
    private String email;

    @Size(max = 1000, message = "{validation.bio.size}")
    private String bio;

    public InstructorForm() {
    }

    // Fills the form with existing data (used by the "edit" page)
    public static InstructorForm fromEntity(Instructor instructor) {
        InstructorForm form = new InstructorForm();
        form.setFirstName(instructor.getFirstName());
        form.setLastName(instructor.getLastName());
        form.setEmail(instructor.getEmail());
        form.setBio(instructor.getBio());
        return form;
    }

    // ---------- Getters and setters ----------

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}