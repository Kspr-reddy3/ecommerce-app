package com.ecommerce.dto;

import lombok.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentRequest {
    private Long orderId;
    private BigDecimal amount;
    private String method; // e.g. "CARD", "UPI", etc.
    private String transactionId; // optional
    private String notes; // optional
}
