package com.sai.Inventory.dto;

import com.sai.Inventory.enums.InventoryStatus;

public record InventoryEvent(
        String orderId,
        String productName,
        Integer quantity,
        InventoryStatus status
) {
}
