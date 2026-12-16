package com.io.github.cawodevelopment.user_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealthCheck() {
        return ResponseEntity
                .status(200)
                .body(Map.of("status", "UP"));
    }
}
