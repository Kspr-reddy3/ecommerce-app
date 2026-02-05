package com.ecommerce.entities;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // amount paid / attempted
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    // e.g. "CARD", "NETBANKING", "UPI", "CASH" — kept as String for simplicity
    private String method;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    // platform transaction id or internal id
    private String transactionId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String notes;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) status = PaymentStatus.PENDING;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
