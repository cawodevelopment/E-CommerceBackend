package com.io.github.cawodevelopment.payment_service.dto;

import com.io.github.cawodevelopment.payment_service.entities.PaymentStatus;

public record PaymentResponse(
        Long orderId,
        PaymentStatus status,
        String providerRef,
        String failureReason
) {}
