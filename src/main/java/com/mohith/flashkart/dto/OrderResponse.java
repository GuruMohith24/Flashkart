package com.mohith.flashkart.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.mohith.flashkart.entity.OrderStatus;

public record OrderResponse(Long id,Long productId,String userId,Integer quantity,BigDecimal totalAmount , OrderStatus status, Instant createdAt) {
    
}
