package com.io.github.cawodevelopment.order_service.dto.inventory;

public record ReservationRequest(Long orderId, Long productId, int quantity) {}
