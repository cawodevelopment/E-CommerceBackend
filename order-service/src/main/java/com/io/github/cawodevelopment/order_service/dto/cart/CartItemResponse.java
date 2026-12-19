package com.io.github.cawodevelopment.order_service.dto.cart;

public record CartItemResponse(
        Long productId,
        int quantity
) {
}
