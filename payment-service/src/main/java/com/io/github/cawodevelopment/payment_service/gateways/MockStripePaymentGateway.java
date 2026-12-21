package com.io.github.cawodevelopment.payment_service.gateways;

import com.io.github.cawodevelopment.payment_service.dto.GatewayResult;
import com.io.github.cawodevelopment.payment_service.dto.PaymentRequest;
import org.springframework.stereotype.Component;

@Component
public class MockStripePaymentGateway implements PaymentGateway {

    @Override
    public GatewayResult charge(PaymentRequest request, String idempotencyKey) {
        String method = request.paymentMethod().toLowerCase();
        String intentId = "pi_mock_" + idempotencyKey;

        if (method.contains("decline")) {
            return new GatewayResult(false, intentId, "card_declined");
        }
        if (method.contains("authentication")) {
            return new GatewayResult(false, intentId, "authentication_required");
        }
        return new GatewayResult(true, intentId, null);
    }
}
