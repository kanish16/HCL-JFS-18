package com.example.cart.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CheckoutResponse(
        Long orderId,
        String cartId,
        BigDecimal totalAmount,
        int itemCount,
        Instant createdAt
) {}