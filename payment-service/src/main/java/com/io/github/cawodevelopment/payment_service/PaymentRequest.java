package com.io.github.cawodevelopment.payment_service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PaymentRequest(
        @NotNull(message = "Order ID is required") Long orderId,
        @PositiveOrZero(message = "Payment amount must be zero or greater") int amountCents,
        @NotBlank(message = "Currency is required") String currency,
        @NotBlank(message = "Payment method is required") String paymentMethod
) {}
