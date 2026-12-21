package com.io.github.cawodevelopment.payment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

public record PaymentRequest(
        @NotNull(message = "Order ID is required")
        @Positive(message = "Order ID must be positive")
        Long orderId,

        @Positive(message = "Payment amount must be greater than zero")
        int amountCents,

        @NotBlank(message = "Currency is required")
        @Pattern(regexp = "(?i)[a-z]{3}", message = "Currency must be a three-letter code")
        String currency,

        @NotBlank(message = "Payment method is required")
        String paymentMethod
) {}
