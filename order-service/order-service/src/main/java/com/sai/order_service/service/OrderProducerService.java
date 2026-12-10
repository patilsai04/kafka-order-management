package com.sai.order_service.service;

import com.sai.order_service.dto.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class OrderProducerService {
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public OrderProducerService(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrder(OrderCreatedEvent event) throws Exception {
        kafkaTemplate.send("orders-topic",
                event.orderId(),
                event
        ).get(10, TimeUnit.SECONDS);
    }
}
