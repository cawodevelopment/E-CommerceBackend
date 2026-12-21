package com.io.github.cawodevelopment.catalog_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductCreateRequest(
        @NotNull(message = "Product name is required")
        String name,

        String description,

        @PositiveOrZero(message = "Product price must be zero or greater")
        int priceCents,

        @NotNull(message = "Product currency is required")
        String currency
) {
}
