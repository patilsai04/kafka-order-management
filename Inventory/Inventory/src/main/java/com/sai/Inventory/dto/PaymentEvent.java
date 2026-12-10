package com.sai.Inventory.dto;
import com.sai.Inventory.enums.PaymentStatus;
import java.math.BigDecimal;

public record PaymentEvent(
        String orderId,
        Long paymentId,
        BigDecimal amount,
        PaymentStatus status,
        String productName,
        Integer quantity
) {
}