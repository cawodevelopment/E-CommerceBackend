package com.io.github.cawodevelopment.catalog_service.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        int priceCents,
        String currency,
        boolean active,
        LocalDate createdAt,
        LocalDate updatedAt
) {
}
