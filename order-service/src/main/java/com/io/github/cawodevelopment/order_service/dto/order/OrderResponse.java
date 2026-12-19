package com.io.github.cawodevelopment.order_service.dto.order;

import com.io.github.cawodevelopment.order_service.entities.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long id,
    OrderStatus orderStatus,
    int totalPriceCents,
    String currency,
    String failureReason,
    LocalDateTime createdAt,
    List<OrderItemResponse> items
) {
}
