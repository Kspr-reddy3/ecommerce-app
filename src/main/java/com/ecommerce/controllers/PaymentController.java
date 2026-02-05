package com.ecommerce.controllers;


import com.ecommerce.dto.CreatePaymentRequest;
import com.ecommerce.dto.PaymentDto;
import com.ecommerce.dto.RefundRequest;
import com.ecommerce.dto.UpdatePaymentStatusRequest;
import com.ecommerce.services.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController { private final PaymentService paymentService;

    // --- Create a new payment (initial state = PENDING)
    @PostMapping("/create")
    public ResponseEntity<PaymentDto> create(@RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentService.createPayment(request));
    }

    // --- Update status (PENDING → PROCESSING, SUCCESS, FAILED, REFUNDED)
    @PutMapping("/{id}/status")
    public ResponseEntity<PaymentDto> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdatePaymentStatusRequest request
    ) {
        return ResponseEntity.ok(paymentService.updatePaymentStatus(id, request));
    }

    // --- Shortcut endpoints (optional but allowed)
    @PutMapping("/{id}/processing")
    public ResponseEntity<PaymentDto> markProcessing(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.markProcessing(id));
    }

    @PutMapping("/{id}/success")
    public ResponseEntity<PaymentDto> markSuccess(
            @PathVariable Long id,
            @RequestParam(required = false) String transactionId
    ) {
        return ResponseEntity.ok(paymentService.markSuccess(id, transactionId));
    }

    @PutMapping("/{id}/failed")
    public ResponseEntity<PaymentDto> markFailed(
            @PathVariable Long id,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(paymentService.markFailed(id, reason));
    }

    // --- Refund
    @PutMapping("/{id}/refund")
    public ResponseEntity<PaymentDto> refund(
            @PathVariable Long id,
            @RequestBody(required = false) RefundRequest request
    ) {
        return ResponseEntity.ok(paymentService.refundPayment(id, request));
    }

    // --- Get single payment
    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPayment(id));
    }

    // --- Get all payments for an order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentDto>> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentsForOrder(orderId));
    }


}
