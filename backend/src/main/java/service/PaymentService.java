package com.savoria.food.service;

import com.savoria.food.dto.PaymentRequest;
import com.savoria.food.dto.PaymentResponse;
import com.savoria.food.entity.Order;
import com.savoria.food.entity.Payment;
import com.savoria.food.enums.PaymentStatus;
import com.savoria.food.exception.BadRequestException;
import com.savoria.food.exception.ResourceNotFoundException;
import com.savoria.food.repository.OrderRepository;
import com.savoria.food.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for payment processing.
 * Simulates payment gateway integration (completed automatically for demo).
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    /**
     * Initiate a payment for an order.
     * For demo purposes, all payments are marked COMPLETED immediately.
     */
    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        log.info("Initiating payment for order: {}, method: {}", request.getOrderId(), request.getMethod());

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.getOrderId()));

        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BadRequestException("Payment already exists for order: " + order.getId());
        }

        // Simulate payment processing — in production, integrate with a real gateway
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotal())
                .method(request.getMethod().toUpperCase())
                .status(PaymentStatus.COMPLETED) // Auto-complete for demo
                .transactionId(transactionId)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment completed: transactionId={}", transactionId);
        return toResponse(saved);
    }

    /**
     * Get payment details by order ID.
     */
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for order id: " + orderId));
        return toResponse(payment);
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    public PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .method(payment.getMethod())
                .transactionId(payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
