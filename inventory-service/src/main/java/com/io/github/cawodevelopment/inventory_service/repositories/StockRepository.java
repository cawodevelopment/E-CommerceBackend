package com.io.github.cawodevelopment.inventory_service.repositories;

import com.io.github.cawodevelopment.inventory_service.entities.Stock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface StockRepository extends JpaRepository<Stock,Long> {

    @Modifying
    @Transactional
    @Query("UPDATE Stock s SET s.quantity = s.quantity - :quantity, s.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE s.productId = :productId AND s.quantity >= :quantity")
    int reserveQuantity(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Modifying
    @Transactional
    @Query("UPDATE Stock s SET s.quantity = s.quantity + :quantity, s.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE s.productId = :productId")
    int releaseQuantity(@Param("productId") Long productId, @Param("quantity") int quantity);
}
