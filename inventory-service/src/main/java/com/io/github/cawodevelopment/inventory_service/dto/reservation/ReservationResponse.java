package com.io.github.cawodevelopment.inventory_service.dto.reservation;

public record ReservationResponse(
        Long id,
        Long orderId,
        Long productId,
        int quantity,
        String status
) {
}
