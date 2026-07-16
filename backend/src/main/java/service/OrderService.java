package com.savoria.food.service;

import com.savoria.food.dto.OrderItemResponse;
import com.savoria.food.dto.OrderRequest;
import com.savoria.food.dto.OrderResponse;
import com.savoria.food.dto.OrderStatusRequest;
import com.savoria.food.entity.*;
import com.savoria.food.enums.OrderStatus;
import com.savoria.food.enums.UserRole;
import com.savoria.food.exception.BadRequestException;
import com.savoria.food.exception.ResourceNotFoundException;
import com.savoria.food.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for order management.
 * Places orders from cart contents, tracks status, handles cancellation.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final FoodItemService foodItemService;
    private final PaymentService paymentService;

    /**
     * Place a new order from the user's current cart.
     */
    @Transactional
    public OrderResponse placeOrder(User user, OrderRequest request) {
        log.info("Placing order for user: {}", user.getEmail());

        Cart cart = cartService.getOrCreateCart(user);

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order: cart is empty");
        }

        // Create order
        Order order = Order.builder()
                .user(user)
                .deliveryAddress(request.getDeliveryAddress())
                .total(cart.getTotal())
                .status(OrderStatus.PLACED)
                .build();

        // Snapshot cart items into order items
        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .foodItem(cartItem.getFoodItem())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getFoodItem().getPrice()) // Snapshot price
                    .build();
            return orderItem;
        }).collect(Collectors.toList());

        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        // Clear cart after placing order
        cartService.clearCart(user);

        log.info("Order placed successfully: id={}, total={}", savedOrder.getId(), savedOrder.getTotal());
        return toResponse(savedOrder);
    }

    /**
     * Get orders for a user (customers see own orders, admins see all).
     */
    public List<OrderResponse> getOrders(User user) {
        List<Order> orders;
        if (user.getRole() == UserRole.ADMIN) {
            orders = orderRepository.findAllByOrderByCreatedAtDesc();
        } else {
            orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        }
        return orders.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Get a specific order by ID.
     */
    public OrderResponse getOrderById(User user, Long id) {
        Order order = findById(id);
        // Customers can only view their own orders
        if (user.getRole() != UserRole.ADMIN && !order.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not have access to this order");
        }
        return toResponse(order);
    }

    /**
     * Update order status (Admin only).
     */
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        log.info("Updating order {} status to {}", id, request.getStatus());
        Order order = findById(id);

        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot update a " + order.getStatus() + " order");
        }

        order.setStatus(request.getStatus());
        return toResponse(orderRepository.save(order));
    }

    /**
     * Cancel an order (only if PLACED status).
     */
    @Transactional
    public OrderResponse cancelOrder(User user, Long id) {
        log.info("Cancelling order {} by user {}", id, user.getEmail());
        Order order = findById(id);

        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("You do not have access to this order");
        }
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Only PLACED orders can be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .total(order.getTotal())
                .deliveryAddress(order.getDeliveryAddress())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::toItemResponse).collect(Collectors.toList()))
                .payment(order.getPayment() != null ? paymentService.toResponse(order.getPayment()) : null)
                .build();
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .foodItem(foodItemService.toResponse(item.getFoodItem()))
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}
