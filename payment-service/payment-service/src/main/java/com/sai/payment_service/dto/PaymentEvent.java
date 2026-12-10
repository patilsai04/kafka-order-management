package com.sai.payment_service.dto;

import com.sai.payment_service.enums.PaymentStatus;

import java.math.BigDecimal;

// Import PaymentStatus from your enums package

public record PaymentEvent(
        String orderId,
        Long paymentId,
        BigDecimal amount,
        PaymentStatus status,
        String productName,
        Integer quantity
) {}