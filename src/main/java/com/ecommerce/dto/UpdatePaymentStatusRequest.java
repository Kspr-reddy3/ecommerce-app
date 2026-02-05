package com.ecommerce.dto;

import com.ecommerce.entities.PaymentStatus;
import lombok.Data;

@Data
public class UpdatePaymentStatusRequest {
    private PaymentStatus status;     // SUCCESS, FAILED, PROCESSING, REFUNDED
    private String transactionId;     // optional
    private String reason;            // optional (used only for FAILED or REFUNDED)
}
