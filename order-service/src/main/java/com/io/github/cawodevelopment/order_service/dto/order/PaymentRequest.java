package com.io.github.cawodevelopment.order_service.dto.order;

public record PaymentRequest(
        Long orderId,
        int amountCents,
        String currency,
        String paymentMethod
) {
}
