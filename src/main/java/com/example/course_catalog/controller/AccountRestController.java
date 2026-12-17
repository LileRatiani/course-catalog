package com.example.course_catalog.controller;

import com.example.course_catalog.config.OpenApiConfig;
import com.example.course_catalog.dto.RegisterRequest;
import com.example.course_catalog.dto.UserResponse;
import com.example.course_catalog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sign-up and "who am I" endpoints.
 */
@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Account", description = "Registration and the logged-in user's profile")
public class AccountRestController {

    private final UserService userService;

    public AccountRestController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/auth/register (public) -> the new account can log in right away with HTTP Basic
    @Operation(summary = "Register a new user",
            description = "Public. The password is stored as a BCrypt hash. 409 if the username is taken.")
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return UserResponse.from(userService.register(request));
    }

    // GET /api/profile (login required)
    @Operation(summary = "Get the logged-in user's profile",
            security = @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH))
    @GetMapping("/profile")
    public UserResponse profile(@Parameter(hidden = true) Authentication authentication) {
        return UserResponse.from(userService.findByUsername(authentication.getName()));
    }
}
