package com.sai.payment_service.service;

import com.sai.payment_service.dto.PaymentEvent;
import com.sai.payment_service.dto.PaymentSuccessEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class PaymentProducerService {
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public PaymentProducerService(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPayment(PaymentEvent event) throws ExecutionException, InterruptedException, TimeoutException {
        kafkaTemplate.send(
                "payments-topic",
                event.orderId(),
                event
        ).get(10, TimeUnit.SECONDS);

    }
}
