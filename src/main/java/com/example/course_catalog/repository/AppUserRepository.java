package com.example.course_catalog.repository;

import com.example.course_catalog.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // SELECT * FROM app_users WHERE username = ?
    // Used by Spring Security on every login
    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
