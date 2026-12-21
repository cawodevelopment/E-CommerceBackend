package com.io.github.cawodevelopment.payment_service;

import com.io.github.cawodevelopment.payment_service.dto.GatewayResult;
import com.io.github.cawodevelopment.payment_service.dto.PaymentRequest;
import com.io.github.cawodevelopment.payment_service.dto.PaymentResponse;
import com.io.github.cawodevelopment.payment_service.entities.Payment;
import com.io.github.cawodevelopment.payment_service.entities.PaymentStatus;
import com.io.github.cawodevelopment.payment_service.gateways.PaymentGateway;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PaymentService {
    private final PaymentRepository repository;
    private final PaymentGateway gateway;
    private final TransactionTemplate transactions;

    public PaymentService(PaymentRepository repository, PaymentGateway gateway, TransactionTemplate transactions) {
        this.repository = repository;
        this.gateway = gateway;
        this.transactions = transactions;
    }

    public PaymentResponse makePayment(PaymentRequest request) {
        Payment existing = repository.findByIdempotencyKey(request.orderId()).orElse(null);
        if (existing != null && existing.getStatus() != PaymentStatus.PENDING) {
            return response(existing);
        }
        if (existing == null) {
            try {
                existing = transactions.execute(status -> repository.saveAndFlush(new Payment(
                        null,
                        request.orderId(),
                        request.amountCents(),
                        request.currency().toLowerCase(),
                        request.paymentMethod(),
                        PaymentStatus.PENDING,
                        null,
                        null
                )));
            } catch (DataIntegrityViolationException race) {
                existing = repository.findByIdempotencyKey(request.orderId()).orElseThrow(() -> race);
                if (existing.getStatus() != PaymentStatus.PENDING) {
                    return response(existing);
                }
            }
        }
        Payment payment = existing;
        GatewayResult result = gateway.charge(request, request.orderId().toString());
        return transactions.execute(status -> {
            payment.setStatus(result.succeeded() ? PaymentStatus.SUCCEEDED : PaymentStatus.FAILED);
            payment.setProviderRef(result.providerRef());
            payment.setFailureReason(result.failureReason());
            return response(repository.save(payment));
        });
    }

    private PaymentResponse response(Payment payment) {
        return new PaymentResponse(
                payment.getIdempotencyKey(),
                payment.getStatus(),
                payment.getProviderRef(),
                payment.getFailureReason()
        );
    }
}
