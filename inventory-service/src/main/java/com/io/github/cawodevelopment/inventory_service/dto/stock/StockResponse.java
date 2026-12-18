package com.io.github.cawodevelopment.inventory_service.dto.stock;

import java.time.LocalDateTime;

public record StockResponse(
        Long productId,
        int quantity,
        LocalDateTime updatedAt
) {
}
