package com.savoria.food.controller;

import com.savoria.food.dto.PaymentRequest;
import com.savoria.food.dto.PaymentResponse;
import com.savoria.food.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Payment Controller — initiate and query payments.
 * All endpoints require authentication.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    /** POST /api/payments — Initiate a payment for an order. */
    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody PaymentRequest request) {
        log.info("POST /api/payments — orderId: {}, method: {}", request.getOrderId(), request.getMethod());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(request));
    }

    /** GET /api/payments/order/{orderId} — Get payment details for a specific order. */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(@PathVariable Long orderId) {
        log.debug("GET /api/payments/order/{}", orderId);
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }
}
