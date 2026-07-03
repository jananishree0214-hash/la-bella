package com.labella.repository;

import com.labella.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByCreatedAtDesc();
    List<Order> findByStatus(Order.OrderStatus status);
    List<Order> findByDeliveryDate(LocalDate date);
    List<Order> findByBalanceAmountGreaterThan(BigDecimal amount);
    long countByStatus(Order.OrderStatus status);
}
