package com.sai.order_service.service;

import com.sai.order_service.dto.PaymentEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerPaymentService {
    private final OrderService orderService;

    public ConsumerPaymentService(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics ="payments-topic",
            groupId = "order-group"
    )
    public void paymentConsumer(PaymentEvent event){
        System.out.println("Payment Result:"+ event.orderId());

        orderService.updateOrderStatus(event);

        System.out.println("Payment result processed z"+event.status());
    }
}
