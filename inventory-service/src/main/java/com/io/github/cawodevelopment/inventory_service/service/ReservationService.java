package com.io.github.cawodevelopment.inventory_service.service;

import com.io.github.cawodevelopment.inventory_service.dto.reservation.ReservationRequest;
import com.io.github.cawodevelopment.inventory_service.dto.reservation.ReservationResponse;
import com.io.github.cawodevelopment.inventory_service.entities.Reservation;
import com.io.github.cawodevelopment.inventory_service.entities.ReservationStatus;
import com.io.github.cawodevelopment.inventory_service.mappers.ReservationMapper;
import com.io.github.cawodevelopment.inventory_service.repositories.ReservationRepository;
import com.io.github.cawodevelopment.inventory_service.repositories.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final StockRepository stockRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationRepository reservationRepository, StockRepository stockRepository, ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.stockRepository = stockRepository;
        this.reservationMapper = reservationMapper;
    }

    @Transactional
    public ReservationResponse reserve(ReservationRequest request) {
        validateReservation(request);

        boolean alreadyExists = reservationRepository
                .findByOrderIdAndProductId(request.orderId(), request.productId())
                .isPresent();
        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation already exists");
        }

        int updatedRows = stockRepository.reserveQuantity(
                request.productId(),
                request.quantity()
        );
        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product does not exist or there is insufficient stock"
            );
        }

        Reservation reservation = new Reservation(
                null,
                request.orderId(),
                request.productId(),
                request.quantity(),
                ReservationStatus.RESERVED,
                LocalDateTime.now()
        );
        return reservationMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse deductReservedQuantityFromStock(Long orderId, ReservationRequest request) {
        Reservation existing = getReservation(orderId, request.productId());
        if (existing.getStatus() == ReservationStatus.RELEASED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Released reservation cannot be committed");
        }

        if (existing.getStatus() == ReservationStatus.RESERVED) {
            existing.setStatus(ReservationStatus.COMMITTED);
            reservationRepository.save(existing);
        }
        return reservationMapper.toReservationResponse(existing);
    }

    @Transactional
    public ReservationResponse releaseProductReservation(Long orderId, ReservationRequest request) {
        Reservation existing = getReservation(orderId, request.productId());
        if (existing.getStatus() == ReservationStatus.COMMITTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Committed reservation cannot be released");
        }

        if (existing.getStatus() == ReservationStatus.RESERVED) {
            int updatedRows = stockRepository.releaseQuantity(existing.getProductId(), existing.getQuantity());
            if (updatedRows == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product stock was not found");
            }
            existing.setStatus(ReservationStatus.RELEASED);
            reservationRepository.save(existing);
        }
        return reservationMapper.toReservationResponse(existing);
    }

    private Reservation getReservation(Long orderId, Long productId) {
        if (orderId == null || productId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order and product IDs are required");
        }
        return reservationRepository.findByOrderIdAndProductId(orderId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation was not found"));
    }

    private void validateReservation(ReservationRequest request) {
        if (request == null || request.orderId() == null || request.productId() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid order, product, and quantity are required");
        }
    }
}
