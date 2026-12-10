
package com.sai.order_service.scheduler;

import com.sai.order_service.dto.OrderCreatedEvent;
import com.sai.order_service.entity.OutboxEvent;
import com.sai.order_service.enums.OutboxStatus;
import com.sai.order_service.repository.OutboxEventRepository;
import com.sai.order_service.service.OrderProducerService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxScheduler.class);

    private final OutboxEventRepository outboxEventRepository;
    private final OrderProducerService orderProducerService;
    private final ObjectMapper objectMapper;

    public OutboxScheduler(
            OutboxEventRepository outboxEventRepository,
            OrderProducerService orderProducerService,
            ObjectMapper objectMapper) {

        this.outboxEventRepository = outboxEventRepository;
        this.orderProducerService = orderProducerService;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository
                        .findTop100ByStatusOrderByCreatedAtAsc(
                                OutboxStatus.PENDING);

        for (OutboxEvent outboxEvent : events) {
            try {
                OrderCreatedEvent event = objectMapper.readValue(
                        outboxEvent.getPayload(),
                        OrderCreatedEvent.class
                );
                // Publish event and wait for ask
                orderProducerService.publishOrder(event);

                //change the status and save it
                outboxEvent.setStatus(OutboxStatus.PUBLISHED);
                outboxEvent.setPublishedAt(LocalDateTime.now());

                outboxEventRepository.save(outboxEvent);

                log.info("Event published: {}", outboxEvent.getEventId());

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                log.error("Outbox publisher interrupted", e);
                return;

            } catch (Exception e) {

                log.error(
                        "Failed to publish outbox event: {}",
                        outboxEvent.getEventId(),
                        e
                );
            }
        }
    }
}
