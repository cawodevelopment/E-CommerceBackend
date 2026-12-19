package com.io.github.cawodevelopment.order_service.dto.order;

import com.io.github.cawodevelopment.order_service.entities.OrderStatus;

import java.time.LocalDateTime;

public record OrderSummaryResponse(
        Long id,
        OrderStatus status,
        long totalCents,
        String currency,
        LocalDateTime createdAt
) {
}
