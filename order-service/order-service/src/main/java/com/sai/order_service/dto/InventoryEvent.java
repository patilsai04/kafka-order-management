package com.sai.order_service.dto;

import com.sai.order_service.enums.InventoryStatus;

public record InventoryEvent(
        String orderId,
        String productName,
        Integer quantity,
        InventoryStatus status
) {
}
