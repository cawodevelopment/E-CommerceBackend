package com.io.github.cawodevelopment.user_service.dto;

import com.io.github.cawodevelopment.user_service.entities.Role;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String email,
        @NotNull
        Role role,
        LocalDate createdDate
) {
}
