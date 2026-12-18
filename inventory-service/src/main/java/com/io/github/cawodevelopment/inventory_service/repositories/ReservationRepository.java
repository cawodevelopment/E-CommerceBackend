package com.io.github.cawodevelopment.inventory_service.repositories;

import com.io.github.cawodevelopment.inventory_service.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation,Long> {
    Optional<Reservation> findByOrderIdAndProductId(Long orderId, Long productId);
}
