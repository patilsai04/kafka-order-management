package com.sai.Inventory.service;

import com.sai.Inventory.dto.InventoryEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class InventoryProducerService {
    private final KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    public InventoryProducerService(KafkaTemplate<String, InventoryEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void publishInventoryEvent(InventoryEvent event) throws ExecutionException, InterruptedException, TimeoutException {
        kafkaTemplate.send(
                "inventory-topic",
                event.orderId(),
                event
        ).get(10, TimeUnit.SECONDS);
    }
}