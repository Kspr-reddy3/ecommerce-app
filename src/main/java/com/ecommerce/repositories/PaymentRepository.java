package com.ecommerce.repositories;

import com.ecommerce.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = com.ecommerce.entities.PaymentStatus.SUCCESS")
    Double sumSuccessfulPayments();
}
