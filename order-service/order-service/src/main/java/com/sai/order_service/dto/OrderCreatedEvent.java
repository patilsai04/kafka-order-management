package com.sai.order_service.dto;

import java.math.BigDecimal;

public record OrderCreatedEvent(
        String orderId,
        String productName,
        BigDecimal amount,
        Integer quantity
) {
}
