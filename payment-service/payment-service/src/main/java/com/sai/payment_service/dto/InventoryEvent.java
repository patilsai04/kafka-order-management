package com.sai.payment_service.dto;

import com.sai.payment_service.enums.InventoryStatus;

public record InventoryEvent(
        String orderId,
        String productName,
        Integer quantity,
        InventoryStatus status
) {
}