package com.example.course_catalog.config;

import com.example.course_catalog.security.RequestLoggingFilter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.SpringAuthorizationEventPublisher;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;

/**
 * Replaces Spring Boot's default security (login form + generated password) with our own rules.
 *
 * Summary:
 *  - Reading data (GET) is public, so are Swagger UI and sign-up.
 *  - Writing data (POST / PUT / DELETE) and /api/profile need a logged-in user.
 *  - Login uses HTTP Basic (an "Authorization: Basic ..." header), no HTML login form.
 *  - Users and their BCrypt password hashes come from the database (DatabaseUserDetailsService).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Pure REST API (and HTTP Basic sends credentials on every request): no CSRF tokens
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // Swagger UI and the OpenAPI JSON it reads
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Spring Boot forwards errors here; it must be reachable to return the error body
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                        // Protected API endpoints
                        .requestMatchers("/api/profile").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/**").authenticated()

                        // HTML pages that only exist to change data (create/edit forms)
                        .requestMatchers(HttpMethod.GET,
                                "/courses/new", "/courses/*/edit",
                                "/instructors/new", "/instructors/*/edit",
                                "/students/new", "/students/*/edit").authenticated()

                        // Everything else that only reads data is public
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()

                        // Any other request (e.g. the HTML forms' POSTs) needs a logged-in user
                        .anyRequest().authenticated())

                .httpBasic(Customizer.withDefaults())
                .logout(Customizer.withDefaults())

                // The H2 console is shown inside <frame>s from the same origin
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                // Logs each API request after login was checked, so the username is known
                .addFilterBefore(new RequestLoggingFilter(), ExceptionTranslationFilter.class);

        return http.build();
    }

    // Publishes "access denied" events so SecurityEventLogger can log them
    @Bean
    public AuthorizationEventPublisher authorizationEventPublisher(ApplicationEventPublisher publisher) {
        return new SpringAuthorizationEventPublisher(publisher);
    }

    // Used to hash passwords when users are created and to check them at login
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
