package com.io.github.cawodevelopment.inventory_service.mappers;

import com.io.github.cawodevelopment.inventory_service.dto.reservation.ReservationResponse;
import com.io.github.cawodevelopment.inventory_service.entities.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponse toReservationResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getProductId(),
                reservation.getQuantity(),
                reservation.getStatus().name()
        );
    }
}
