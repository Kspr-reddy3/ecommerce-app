package com.ecommerce.repositories;

import com.ecommerce.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("select coalesce(sum(o.totalAmount),0) from Order o")
    BigDecimal sumTotalAmount();
}
