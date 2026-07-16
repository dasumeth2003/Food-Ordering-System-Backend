package com.savoria.food.dto;

import com.savoria.food.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderStatusRequest {
    @NotNull(message = "Status is required")
    private OrderStatus status;
}
