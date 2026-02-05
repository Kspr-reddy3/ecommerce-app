package com.ecommerce.repositories;

import com.ecommerce.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // total items sold
    @Query("select coalesce(sum(oi.quantity),0) from OrderItem oi")
    Long sumQuantitySold();

    // revenue by product (for top products)
    @Query("select oi.product.id as pid, oi.product.name as pname, sum(oi.quantity) as qty, sum(oi.price * oi.quantity) as revenue " +
            "from OrderItem oi group by oi.product.id, oi.product.name order by sum(oi.quantity) desc")
    List<Object[]> revenueAndQtyByProduct();

}
