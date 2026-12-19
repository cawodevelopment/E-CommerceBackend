package com.io.github.cawodevelopment.payment_service;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/payments")
public class PaymentController {

    @PostMapping
    public String makePayment(@Valid @RequestBody PaymentRequest request) {
        return "Payment made.";
    }
}
