package com.savoria.food.controller;

import com.savoria.food.dto.OrderRequest;
import com.savoria.food.dto.OrderResponse;
import com.savoria.food.dto.OrderStatusRequest;
import com.savoria.food.entity.User;
import com.savoria.food.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Order Controller — place, track, update, and cancel orders.
 * Customers see only their own orders. Admins see all orders.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    /** POST /api/orders — Place a new order from the cart. */
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@AuthenticationPrincipal User user,
                                                    @Valid @RequestBody OrderRequest request) {
        log.info("POST /api/orders — user: {}", user.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(user, request));
    }

    /**
     * GET /api/orders — Get orders.
     * Customers see their own; ADMIN sees all.
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(@AuthenticationPrincipal User user) {
        log.debug("GET /api/orders — user: {}", user.getEmail());
        return ResponseEntity.ok(orderService.getOrders(user));
    }

    /** GET /api/orders/{id} — Get a specific order by ID. */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@AuthenticationPrincipal User user,
                                                      @PathVariable Long id) {
        log.debug("GET /api/orders/{} — user: {}", id, user.getEmail());
        return ResponseEntity.ok(orderService.getOrderById(user, id));
    }

    /** PUT /api/orders/{id}/status — Update order status. [ADMIN] */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody OrderStatusRequest request) {
        log.info("PUT /api/orders/{}/status — status: {}", id, request.getStatus());
        return ResponseEntity.ok(orderService.updateStatus(id, request));
    }

    /** PUT /api/orders/{id}/cancel — Cancel an order (PLACED status only). */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@AuthenticationPrincipal User user,
                                                     @PathVariable Long id) {
        log.info("PUT /api/orders/{}/cancel — user: {}", id, user.getEmail());
        return ResponseEntity.ok(orderService.cancelOrder(user, id));
    }
}
