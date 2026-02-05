package com.ecommerce.services;

import com.ecommerce.dto.PaymentDto;
import com.ecommerce.dto.CreatePaymentRequest;
import com.ecommerce.dto.RefundRequest;
import com.ecommerce.dto.UpdatePaymentStatusRequest;

import java.util.List;

public interface PaymentService {
    PaymentDto createPayment(CreatePaymentRequest request);
    PaymentDto markProcessing(Long paymentId);
    PaymentDto markSuccess(Long paymentId, String transactionId);
    PaymentDto markFailed(Long paymentId, String reason);
    PaymentDto refundPayment(Long paymentId, RefundRequest request);
    PaymentDto getPayment(Long id);
    List<PaymentDto> getPaymentsForOrder(Long orderId);
    // ✅ NEW METHOD
    PaymentDto updatePaymentStatus(Long id, UpdatePaymentStatusRequest request);
}
