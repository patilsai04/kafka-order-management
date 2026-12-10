package com.sai.Inventory.schedular;

import com.sai.Inventory.dto.InventoryEvent;
import com.sai.Inventory.entity.OutboxEvent;
import com.sai.Inventory.enums.OutboxStatus;
import com.sai.Inventory.repository.OutboxEventRepository;
import com.sai.Inventory.service.InventoryProducerService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxSchedular {
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final InventoryProducerService inventoryProducerService;

    public OutboxSchedular(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper, InventoryProducerService inventoryProducerService) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.inventoryProducerService = inventoryProducerService;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvent(){
        List<OutboxEvent> events = outboxEventRepository
                .findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for(OutboxEvent outboxEvent : events){
            try{
                InventoryEvent inventoryEvent = objectMapper.readValue(
                        outboxEvent.getPayload(),
                        InventoryEvent.class
                );
                inventoryProducerService.publishInventoryEvent(inventoryEvent);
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
