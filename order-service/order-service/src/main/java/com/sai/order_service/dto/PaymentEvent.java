package com.sai.order_service.dto;

import com.sai.order_service.enums.PaymentStatus;
import java.math.BigDecimal;

public record PaymentEvent(
        String orderId,
        Long paymentId,
        BigDecimal amount,
        PaymentStatus status
) {
}