package com.io.github.cawodevelopment.inventory_service.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="stock")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    @Id
    @Column(name="product_id")
    private Long productId;

    @Column(nullable=false)
    private int quantity;

    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;
}
