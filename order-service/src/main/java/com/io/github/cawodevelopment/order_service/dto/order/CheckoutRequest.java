package com.io.github.cawodevelopment.order_service.dto.order;

import jakarta.validation.constraints.Pattern;

public record CheckoutRequest(
    @Pattern(regexp = "^pm_[A-Za-z0-9_]+$", message = "must be a Stripe payment method ID like pm_card_visa")
    String paymentMethod) {

    public String paymentMethodOrDefault() {
        return paymentMethod == null ? "pm_card_visa" : paymentMethod;
    }
}
