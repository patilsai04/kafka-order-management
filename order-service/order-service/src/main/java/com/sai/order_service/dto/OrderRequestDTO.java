package com.sai.order_service.dto;

import java.math.BigDecimal;

public record OrderRequestDTO(
        String productName,
        BigDecimal amount,
        Integer quantity
) {
}