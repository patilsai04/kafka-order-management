package com.sai.order_service.service;

import com.sai.order_service.dto.InventoryEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerInventoryService {
    private final OrderService orderService;

    public ConsumerInventoryService(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "inventory-topic",
            groupId = "order-inventory-group",
            containerFactory =
                    "inventoryKafkaListenerContainerFactory"
    )
    public void consume(InventoryEvent event){
        orderService.handleInventoryResult(event);

        System.out.println("Inventory result received: " + event.status());
    }
}
