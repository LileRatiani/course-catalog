package com.example.course_catalog.service;

import com.example.course_catalog.dto.RegisterRequest;
import com.example.course_catalog.entity.AppUser;
import com.example.course_catalog.exception.BusinessRuleException;
import com.example.course_catalog.exception.NotFoundException;
import com.example.course_catalog.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User " + username + " was not found"));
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
            throw new BusinessRuleException("username", "This username is already taken");
        }
        // Only the BCrypt hash is stored in the database
        return appUserRepository.save(new AppUser(normalized, passwordEncoder.encode(rawPassword), role));
    }
}
