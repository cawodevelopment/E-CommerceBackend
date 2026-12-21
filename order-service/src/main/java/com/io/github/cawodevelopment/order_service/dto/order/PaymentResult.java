package com.io.github.cawodevelopment.order_service.dto.order;

public record PaymentResult(
        Long orderId,
        String status,
        String providerRef,
        String failureReason
) {}
