package com.io.github.cawodevelopment.inventory_service.dto.reservation;

public record ReservationRequest(
        Long orderId,
        Long productId,
        int quantity
) {
}
