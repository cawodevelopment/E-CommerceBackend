package com.io.github.cawodevelopment.catalog_service.dto;

public record ProductCreateRequest(
        String name,
        String description,
        int priceCents,
        String currency
) {
}
