package com.example.course_catalog.dto;

import com.example.course_catalog.entity.AppUser;

/**
 * Public view of an account: the password hash is never returned.
 */
public record UserResponse(Long id, String username, String role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }
}
