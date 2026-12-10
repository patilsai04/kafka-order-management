package com.sai.payment_service.service;

import com.sai.payment_service.dto.InventoryEvent;
import com.sai.payment_service.dto.OrderCreatedEvent;
import com.sai.payment_service.dto.PaymentEvent;
import com.sai.payment_service.entity.OutboxEvent;
import com.sai.payment_service.entity.Payment;
import com.sai.payment_service.enums.OutboxStatus;
import com.sai.payment_service.enums.PaymentStatus;
import com.sai.payment_service.repository.OutboxEventRepository;
import com.sai.payment_service.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public PaymentService(PaymentRepository paymentRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void ProcessPayment(OrderCreatedEvent event){

        //check the duplicate processing.
        Optional<Payment> existingEvent = paymentRepository
                .findByOrderId(event.orderId());
        if(existingEvent.isPresent()){
            existingEvent.get();
        }

        //Create Payments.
        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setAmount(event.amount());
        payment.setProductName(event.productName());
        payment.setQuantity(event.quantity());
        BigDecimal availableBalance = new BigDecimal(10000);

        if(event.amount().signum()>0 && event.amount().compareTo(availableBalance)<=0){
            payment.setStatus(PaymentStatus.SUCCESS);
        }else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        Payment savedPayment = paymentRepository.save(payment);

        PaymentEvent paymentEvent = new PaymentEvent(
                savedPayment.getOrderId(),
                savedPayment.getPaymentId(),
                savedPayment.getAmount(),
                savedPayment.getStatus(),
                savedPayment.getProductName(),
                savedPayment.getQuantity()
        );
        // Save outbox event
        saveOutboxEvent(paymentEvent);
    }

    @Transactional
    public void handleRefund(InventoryEvent event){
        //fetch the payment also we applied the lock over here..
        Payment payment = paymentRepository.findByOrderIdForUpdate(event.orderId())
                .orElseThrow();

        // Step 2: Idempotency check
        if(payment.getStatus() == PaymentStatus.REFUNDED){
            new PaymentEvent(
                    payment.getOrderId(),
                    payment.getPaymentId(),
                    payment.getAmount(),
                    payment.getStatus(),
                    payment.getProductName(),
                    payment.getQuantity()
            );
        }

        //validity check.
        if(payment.getStatus() != PaymentStatus.SUCCESS){
            throw new IllegalArgumentException("only successful payment can be refunded");
        }
 //simulated result
        payment.setStatus(PaymentStatus.REFUNDED);
        PaymentEvent paymentEvent = new PaymentEvent(
                payment.getOrderId(),
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getProductName(),
                payment.getQuantity()
        );

        saveOutboxEvent(paymentEvent);
    }

    // crated common method for save the outbox event so we can
    // use is both side for refund payments and the payment event also.
    private void saveOutboxEvent(PaymentEvent event) {
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(
                UUID.randomUUID().toString()
        );
        outboxEvent.setAggregateId(event.orderId());
        outboxEvent.setEventType("PaymentEvent");
        outboxEvent.setTopic("payments-topic");
        outboxEvent.setPayload(
                objectMapper.writeValueAsString(event)
        );
        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxEventRepository.save(outboxEvent);
    }
}
