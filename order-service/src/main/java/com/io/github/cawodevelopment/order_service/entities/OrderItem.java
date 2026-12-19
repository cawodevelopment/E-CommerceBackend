package com.io.github.cawodevelopment.order_service.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    @NotNull
    private  Long orderId;

    @Column(name = "product_id")
    @NotNull
    private Long productId;

    @PositiveOrZero
    @NotNull
    private int quantity;

    @Column(name = "unit_price_cents")
    @PositiveOrZero
    @NotNull
    private int unitPriceCents;
}
