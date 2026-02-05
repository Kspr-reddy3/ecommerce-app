package com.ecommerce.repositories;

import com.ecommerce.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {
    long countByStockLessThanEqual(int stock);
    long countByStock(int stock); // for out of stock
    // count products with stock = 0
    @Query("select count(p) from Product p where p.stock <= 0")
    Long countOutOfStock();

    // count products with stock below threshold
    @Query("select count(p) from Product p where p.stock > 0 and p.stock < :threshold")
    Long countLowStock(long threshold);
}
