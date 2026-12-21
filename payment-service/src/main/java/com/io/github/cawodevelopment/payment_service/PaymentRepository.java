package com.io.github.cawodevelopment.payment_service;

import com.io.github.cawodevelopment.payment_service.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByIdempotencyKey(Long idempotencyKey);
}
