package com.sai.Inventory.service;

import com.sai.Inventory.dto.InventoryEvent;
import com.sai.Inventory.dto.PaymentEvent;
import com.sai.Inventory.enums.PaymentStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerPaymentService {
    private final InventoryService inventoryService;
    private final InventoryProducerService inventoryProducerService;

    public ConsumerPaymentService(InventoryService inventoryService, InventoryProducerService inventoryProducerService) {
        this.inventoryService = inventoryService;
        this.inventoryProducerService = inventoryProducerService;
    }

    @KafkaListener(
            topics = "payments-topic",
            groupId = "inventory-group"
    )
    public void consume(PaymentEvent event){
        System.out.println("Received Payment Event: " + event);
        System.out.println("Order ID: " + event.orderId());
        System.out.println("Product Name: " + event.productName());
        System.out.println("Quantity: " + event.quantity());
        System.out.println("Payment Status: " + event.status());

       if(event.status() != PaymentStatus.SUCCESS){
           return;
       }
       inventoryService.reserveInventory(event);

//       inventoryProducerService.publishInventoryEvent(inventoryEvent);
//
//       System.out.println("Inventory result: "+inventoryEvent.status());
    }
}
