package com.io.github.cawodevelopment.inventory_service.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_reservation_order_product", columnNames = {"order_id", "product_id"})
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="order_id", nullable=false)
    private Long orderId;

    @Column(name="product_id", nullable=false)
    private Long productId;

    @Column(nullable=false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private ReservationStatus status;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;
}
