package com.ecommerce.services.impl;

import com.ecommerce.dto.CreatePaymentRequest;
import com.ecommerce.dto.PaymentDto;
import com.ecommerce.dto.RefundRequest;
import com.ecommerce.dto.UpdatePaymentStatusRequest;
import com.ecommerce.entities.Order;
import com.ecommerce.entities.OrderStatus;
import com.ecommerce.entities.Payment;
import com.ecommerce.entities.PaymentStatus;
import com.ecommerce.repositories.OrderRepository;
import com.ecommerce.repositories.PaymentRepository;
import com.ecommerce.services.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

        private final PaymentRepository paymentRepository;
        private final OrderRepository orderRepository;

        private PaymentDto toDto(Payment p) {
            return PaymentDto.builder()
                    .id(p.getId())
                    .orderId(p.getOrder() != null ? p.getOrder().getId() : null)
                    .amount(p.getAmount())
                    .method(p.getMethod())
                    .status(p.getStatus())
                    .transactionId(p.getTransactionId())
                    .createdAt(p.getCreatedAt())
                    .updatedAt(p.getUpdatedAt())
                    .notes(p.getNotes())
                    .build();
        }
    private PaymentDto mapToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrder().getId());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setMethod(payment.getMethod());
        dto.setTransactionId(payment.getTransactionId());
        dto.setNotes(payment.getNotes());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }

        @Override
        public PaymentDto createPayment(CreatePaymentRequest request) {
            var order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Optional validation: amount must match order total (or <=)
            BigDecimal amount = request.getAmount();

// Convert order total (Double) → BigDecimal
            BigDecimal orderAmount = BigDecimal.valueOf(order.getTotalAmount());

// If amount is null → use order total
            if (amount == null) {
                amount = orderAmount;
            }

// Validate payment amount
            if (amount.compareTo(orderAmount) > 0) {
                throw new RuntimeException("Payment amount cannot exceed order total");
            }


            Payment p = Payment.builder()
                    .order(order)
                    .amount(amount)
                    .method(request.getMethod())
                    .transactionId(request.getTransactionId())
                    .status(PaymentStatus.PENDING)
                    .notes(request.getNotes())
                    .build();

            p = paymentRepository.save(p);
            return toDto(p);
        }

        @Override
        public PaymentDto markProcessing(Long paymentId) {
            Payment p = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
            p.setStatus(PaymentStatus.PROCESSING);
            p = paymentRepository.save(p);
            return toDto(p);
        }

        @Override
        public PaymentDto markSuccess(Long paymentId, String transactionId) {
            Payment p = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
            p.setStatus(PaymentStatus.SUCCESS);
            if (transactionId != null && !transactionId.isBlank()) p.setTransactionId(transactionId);
            p = paymentRepository.save(p);

            // Optionally update order status to CONFIRMED
            Order o = p.getOrder();
            if (o != null) {
                try {
                    o.setStatus(OrderStatus.CONFIRMED);
                    orderRepository.save(o);
                } catch (Exception ignore) {
                    // don't fail payment marking if order status update fails
                }
            }

            return toDto(p);
        }

        @Override
        public PaymentDto markFailed(Long paymentId, String reason) {
            Payment p = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
            p.setStatus(PaymentStatus.FAILED);
            if (reason != null) {
                String old = p.getNotes() == null ? "" : p.getNotes() + " | ";
                p.setNotes(old + "FAILED_REASON: " + reason);
            }
            p = paymentRepository.save(p);
            return toDto(p);
        }

        @Override
        public PaymentDto refundPayment(Long paymentId, RefundRequest request) {
            Payment p = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            if (p.getStatus() != PaymentStatus.SUCCESS) {
                throw new RuntimeException("Only SUCCESS payments can be refunded");
            }

            // For simple flow, mark existing payment as REFUNDED and store reason
            p.setStatus(PaymentStatus.REFUNDED);
            String old = p.getNotes() == null ? "" : p.getNotes() + " | ";
            p.setNotes(old + "REFUND_REASON: " + (request != null ? request.getReason() : "N/A"));
            p = paymentRepository.save(p);

            // Optionally update order status back to PENDING or REFUNDED depending on your business logic
            Order o = p.getOrder();
            if (o != null) {
                try {
                    o.setStatus(OrderStatus.CANCELLED); // or a REFUNDED status if you have one
                    orderRepository.save(o);
                } catch (Exception ignore) {}
            }

            return toDto(p);
        }

        @Override
        public PaymentDto getPayment(Long id) {
            Payment p = paymentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
            return toDto(p);
        }

        @Override
        public List<PaymentDto> getPaymentsForOrder(Long orderId) {
            return paymentRepository.findByOrderId(orderId).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        }
    @Override
    public PaymentDto updatePaymentStatus(Long id, UpdatePaymentStatusRequest request) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        switch (request.getStatus()) {

            case PROCESSING:
                payment.setStatus(PaymentStatus.PROCESSING);
                break;

            case SUCCESS:
                payment.setStatus(PaymentStatus.SUCCESS);
                if (request.getTransactionId() != null) {
                    payment.setTransactionId(request.getTransactionId());
                }
                break;

            case FAILED:
                payment.setStatus(PaymentStatus.FAILED);
                if (request.getReason() != null) {
                    payment.setNotes(request.getReason());
                }
                break;

            case REFUNDED:
                payment.setStatus(PaymentStatus.REFUNDED);
                if (request.getReason() != null) {
                    payment.setNotes(request.getReason());
                }
                break;

            default:
                throw new RuntimeException("Invalid payment status");
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        return mapToDto(payment);
    }

    }
