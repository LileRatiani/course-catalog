package com.example.course_catalog.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI settings.
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * OpenAPI JSON: http://localhost:8080/v3/api-docs
 *
 * The "basicAuth" scheme adds the "Authorize" button to Swagger UI. Operations marked with
 * @SecurityRequirement(name = "basicAuth") then send the entered username/password.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Course Catalog API",
        version = "1.0",
        description = """
                REST API for courses, instructors and students.
                GET endpoints are public. POST, PUT, DELETE and /api/profile need HTTP Basic login:
                click **Authorize** and use a sample account (admin / admin123 or user / user123)
                or create one with POST /api/auth/register."""))
@SecurityScheme(name = OpenApiConfig.BASIC_AUTH, type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {

    public static final String BASIC_AUTH = "basicAuth";
}
