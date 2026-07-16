package com.savoria.food.service;

import com.savoria.food.dto.UserResponse;
import com.savoria.food.dto.UserUpdateRequest;
import com.savoria.food.entity.User;
import com.savoria.food.exception.ResourceNotFoundException;
import com.savoria.food.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for user management.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    /**
     * Get current user's profile.
     */
    public UserResponse getProfile(User user) {
        return toResponse(user);
    }

    /**
     * Update current user's profile.
     */
    public UserResponse updateProfile(User user, UserUpdateRequest request) {
        log.info("Updating profile for user: {}", user.getEmail());
        if (request.getName() != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        return toResponse(userRepository.save(user));
    }

    /**
     * Get all users (Admin only).
     */
    public List<UserResponse> getAllUsers() {
        log.debug("Admin fetching all users");
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID (Admin only).
     */
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return toResponse(user);
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .phone(user.getPhone())
                .address(user.getAddress())
                .build();
    }
}
