package com.io.github.cawodevelopment.catalog_service.dto;

public record ProductUpdateRequest(
        String name,
        String description,
        int priceCents,
        String currency,
        boolean active
) {
}
