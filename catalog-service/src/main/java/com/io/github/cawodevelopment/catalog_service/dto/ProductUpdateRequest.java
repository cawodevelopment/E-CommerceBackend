package com.io.github.cawodevelopment.catalog_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductUpdateRequest(
        @NotNull(message = "Product name is required")
        String name,

        String description,

        @NotNull(message = "Product price is required")
        @PositiveOrZero(message = "Product price must be zero or greater")
        int priceCents,

        @NotNull(message = "Product currency is required")
        String currency,

        @NotNull
        boolean active
) {
}
