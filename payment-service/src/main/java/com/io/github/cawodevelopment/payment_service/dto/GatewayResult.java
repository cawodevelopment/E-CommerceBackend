package com.io.github.cawodevelopment.payment_service.dto;

public record GatewayResult(
        boolean succeeded,
        String providerRef,
        String failureReason
) {}