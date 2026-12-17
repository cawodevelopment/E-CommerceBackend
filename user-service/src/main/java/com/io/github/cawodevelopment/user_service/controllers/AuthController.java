package com.io.github.cawodevelopment.user_service.controllers;

import com.io.github.cawodevelopment.user_service.dto.AuthResponse;
import com.io.github.cawodevelopment.user_service.dto.LoginRequest;
import com.io.github.cawodevelopment.user_service.dto.RegisterRequest;
import com.io.github.cawodevelopment.user_service.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(authService.loginUser(request));
    }
}
