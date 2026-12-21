package com.io.github.cawodevelopment.payment_service.gateways;

import com.io.github.cawodevelopment.payment_service.dto.GatewayResult;
import com.io.github.cawodevelopment.payment_service.dto.PaymentRequest;

public interface PaymentGateway {

    GatewayResult charge(
            PaymentRequest request,
            String idempotencyKey
    );
}
