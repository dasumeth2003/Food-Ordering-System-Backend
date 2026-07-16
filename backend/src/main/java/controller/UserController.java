package com.savoria.food.controller;

import com.savoria.food.dto.UserResponse;
import com.savoria.food.dto.UserUpdateRequest;
import com.savoria.food.entity.User;
import com.savoria.food.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Controller — profile management and admin user operations.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    /** GET /api/users/me — Get the current user's profile. */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal User user) {
        log.debug("GET /api/users/me — user: {}", user.getEmail());
        return ResponseEntity.ok(userService.getProfile(user));
    }

    /** PUT /api/users/me — Update the current user's profile. */
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(@AuthenticationPrincipal User user,
                                                      @RequestBody UserUpdateRequest request) {
        log.info("PUT /api/users/me — user: {}", user.getEmail());
        return ResponseEntity.ok(userService.updateProfile(user, request));
    }

    /** GET /api/users — List all users. [ADMIN] */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.debug("GET /api/users");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /** GET /api/users/{id} — Get a user by ID. [ADMIN] */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        log.debug("GET /api/users/{}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
