package com.io.github.cawodevelopment.user_service.dto;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String email,
        com.io.github.cawodevelopment.user_service.entities.@jakarta.validation.constraints.NotNull Role role,
        LocalDate createdDate
) {
}
