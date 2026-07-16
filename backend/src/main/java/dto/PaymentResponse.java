package com.savoria.food.dto;

import com.savoria.food.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private Double amount;
    private PaymentStatus status;
    private String method;
    private String transactionId;
    private LocalDateTime createdAt;
}
