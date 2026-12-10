package com.sai.payment_service.service;

import com.sai.payment_service.dto.InventoryEvent;
import com.sai.payment_service.dto.PaymentEvent;


import com.sai.payment_service.enums.InventoryStatus;
import com.sai.payment_service.enums.PaymentStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerInventoryService {

    private final PaymentService paymentService;

    private final PaymentProducerService producerService;

    public ConsumerInventoryService(
            PaymentService paymentService,
            PaymentProducerService producerService) {

        this.paymentService = paymentService;
        this.producerService = producerService;
    }

    @KafkaListener(
            topics = "inventory-topic",
            groupId = "payment-inventory-group",
            containerFactory =
                    "inventoryKafkaListenerContainerFactory"
    )
    public void consume(InventoryEvent event) {

        if (event.status() != InventoryStatus.FAILED) {
            return;
        }

        paymentService.handleRefund(event);

//        producerService.publishPayment(paymentEvent);

//        System.out.println(
//                "Refund result: " + paymentEvent.status()
        //);
    }
}