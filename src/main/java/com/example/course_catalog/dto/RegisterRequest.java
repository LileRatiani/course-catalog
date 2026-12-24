package com.example.course_catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * JSON body for POST /api/auth/register.
 */
public class RegisterRequest {

    @Schema(example = "john")
    @NotBlank(message = "{validation.username.required}")
    @Size(min = 3, max = 50, message = "{validation.username.size}")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "{validation.username.pattern}")
    private String username;

    // BCrypt only uses the first 72 bytes of a password
    @Schema(example = "secret123")
    @NotBlank(message = "{validation.password.required}")
    @Size(min = 6, max = 72, message = "{validation.password.size}")
    private String password;

    public RegisterRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
