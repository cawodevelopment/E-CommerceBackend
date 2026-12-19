package com.io.github.cawodevelopment.order_service.dto.order;

public record OrderItemResponse(
        Long productId,
        int quantity,
        long unitPriceCents
) {
}
