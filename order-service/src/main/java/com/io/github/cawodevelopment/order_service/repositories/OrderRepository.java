package com.io.github.cawodevelopment.order_service.repositories;

import com.io.github.cawodevelopment.order_service.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
    java.util.List<Order> findAllByUserId(Long userId);
    java.util.Optional<Order> findByIdAndUserId(Long id, Long userId);
}
