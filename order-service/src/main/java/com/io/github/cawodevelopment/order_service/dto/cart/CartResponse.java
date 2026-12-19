package com.io.github.cawodevelopment.order_service.dto.cart;

import java.util.List;

public record CartResponse(
        Long cartId,
        List<CartItemResponse> items
) {
}
