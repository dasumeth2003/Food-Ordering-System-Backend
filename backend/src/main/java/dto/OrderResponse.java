package com.savoria.food.dto;

import com.savoria.food.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private OrderStatus status;
    private List<OrderItemResponse> items;
    private Double total;
    private String deliveryAddress;
    private LocalDateTime createdAt;
    private PaymentResponse payment;
}
