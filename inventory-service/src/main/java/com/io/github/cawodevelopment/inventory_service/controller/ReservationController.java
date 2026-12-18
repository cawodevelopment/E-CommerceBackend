package com.io.github.cawodevelopment.inventory_service.controller;

import com.io.github.cawodevelopment.inventory_service.dto.reservation.ReservationRequest;
import com.io.github.cawodevelopment.inventory_service.dto.reservation.ReservationResponse;
import com.io.github.cawodevelopment.inventory_service.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> reserve(@RequestBody ReservationRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservationService.reserve(request));
    }

    @PostMapping("/{orderId}/commit")
    public ResponseEntity<ReservationResponse> deductReservedQuantityFromStock(
            @PathVariable Long orderId,
            @RequestBody ReservationRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reservationService.deductReservedQuantityFromStock(orderId, request));
    }

    @PostMapping("/{orderId}/release")
    public ResponseEntity<ReservationResponse> releaseProductReservation(
            @PathVariable Long orderId,
            @RequestBody ReservationRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reservationService.releaseProductReservation(orderId, request));
    }
}
