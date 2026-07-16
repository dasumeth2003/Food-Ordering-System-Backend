package com.savoria.food.controller;

import com.savoria.food.dto.AuthResponse;
import com.savoria.food.dto.SignInRequest;
import com.savoria.food.dto.SignUpRequest;
import com.savoria.food.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller — handles Sign Up and Sign In.
 * All endpoints are public (no JWT required).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    /**
     * POST /api/auth/signup — Register a new customer account.
     */
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        log.info("POST /api/auth/signup — email: {}", request.getEmail());
        AuthResponse response = authService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/auth/signin — Authenticate and receive JWT token.
     */
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody SignInRequest request) {
        log.info("POST /api/auth/signin — email: {}", request.getEmail());
        return ResponseEntity.ok(authService.signIn(request));
    }
}
