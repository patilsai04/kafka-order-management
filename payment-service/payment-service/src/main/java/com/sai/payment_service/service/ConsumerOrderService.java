package com.sai.payment_service.service;

import com.sai.payment_service.dto.OrderCreatedEvent;

import com.sai.payment_service.dto.PaymentEvent;
import com.sai.payment_service.dto.PaymentSuccessEvent;
import com.sai.payment_service.entity.Payment;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerOrderService {

    private final PaymentProducerService paymentProducerService;
    private final PaymentService paymentService;

    public ConsumerOrderService(PaymentProducerService paymentProducerService, PaymentService paymentService) {
        this.paymentProducerService = paymentProducerService;
        this.paymentService = paymentService;
    }

    @KafkaListener(
            topics = "orders-topic",
            groupId = "payment-group"
    )
    public void consume(
            OrderCreatedEvent event
    ) {
        System.out.println("Processing Order: " + event.orderId());
        paymentService.ProcessPayment(event);
    }
}
