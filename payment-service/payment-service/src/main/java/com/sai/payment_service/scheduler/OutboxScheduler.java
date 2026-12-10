package com.sai.payment_service.scheduler;

import com.sai.payment_service.dto.PaymentEvent;
import com.sai.payment_service.entity.OutboxEvent;
import com.sai.payment_service.enums.OutboxStatus;
import com.sai.payment_service.repository.OutboxEventRepository;
import com.sai.payment_service.service.PaymentProducerService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxScheduler {
    private final OutboxEventRepository outboxEventRepository;
    private final PaymentProducerService producerService;
    private final ObjectMapper objectMapper;

    public OutboxScheduler(OutboxEventRepository outboxEventRepository, PaymentProducerService producerService, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.producerService = producerService;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents(){
        List<OutboxEvent> event = outboxEventRepository
                .findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for(OutboxEvent outboxEvent: event){
            try{
                PaymentEvent paymentEvent = objectMapper.readValue(
                        outboxEvent.getPayload(),
                        PaymentEvent.class
                );
                producerService.publishPayment(paymentEvent);
                System.out.println("payment processed msg: "+outboxEvent.getStatus());
                outboxEvent.setStatus(OutboxStatus.PUBLISHED);
                outboxEvent.setPublishedAt(LocalDateTime.now());

                //save
                outboxEventRepository.save(outboxEvent);
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
                return;
            }catch(Exception e){
                System.err.println("Publication Failed: "+outboxEvent.getEventId());
            }
        }
    }
}
