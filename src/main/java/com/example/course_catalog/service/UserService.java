package com.example.course_catalog.service;

import com.example.course_catalog.dto.RegisterRequest;
import com.example.course_catalog.entity.AppUser;
import com.example.course_catalog.exception.BusinessRuleException;
import com.example.course_catalog.exception.NotFoundException;
import com.example.course_catalog.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("error.user.notFound", username));
    }

    @Transactional(readOnly = true)
    public boolean hasAnyUsers() {
        return appUserRepository.count() > 0;
    }

    // Public sign-up: every new account gets the USER role
    @Transactional
    public AppUser register(RegisterRequest request) {
        return create(request.getUsername(), request.getPassword(), "USER");
    }

    @Transactional
    public AppUser create(String username, String rawPassword, String role) {
        String normalized = username.trim().toLowerCase();
        if (appUserRepository.existsByUsername(normalized)) {
            throw BusinessRuleException.onField("username", "error.user.usernameTaken");
        }
        // Only the BCrypt hash is stored in the database (and the password is never logged)
        AppUser saved = appUserRepository.save(new AppUser(normalized, passwordEncoder.encode(rawPassword), role));
        log.info("User account created: id={}, username='{}', role={}", saved.getId(), saved.getUsername(), role);
        return saved;
    }
}
