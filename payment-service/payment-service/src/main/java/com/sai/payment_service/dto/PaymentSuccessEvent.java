package com.sai.payment_service.dto;

import java.math.BigDecimal;

public record PaymentSuccessEvent(
        String orderId,
        BigDecimal amount,
        String status
) {
}