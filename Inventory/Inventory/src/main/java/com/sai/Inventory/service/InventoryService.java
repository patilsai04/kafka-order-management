package com.sai.Inventory.service;

import com.sai.Inventory.entity.Inventory;
import com.sai.Inventory.dto.InventoryEvent;
import com.sai.Inventory.entity.InventoryReservation;
import com.sai.Inventory.entity.OutboxEvent;
import com.sai.Inventory.enums.InventoryStatus;
import com.sai.Inventory.dto.PaymentEvent;
import com.sai.Inventory.enums.OutboxStatus;
import com.sai.Inventory.repository.InventoryRepository;
import com.sai.Inventory.repository.InventoryReservationRepository;
import com.sai.Inventory.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository inventoryReservationRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public InventoryService(InventoryRepository inventoryRepository, InventoryReservationRepository inventoryReservationRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryReservationRepository = inventoryReservationRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void reserveInventory(PaymentEvent event){
        if(event.quantity() == null || event.quantity()<=0){
            throw  new IllegalArgumentException("Invalid quantity");
        }
        //acquire lock
        Inventory inventory = inventoryRepository
                .findByProductNameForUpdate(event.productName())
                .orElse(null);

        // check the event is duplicate or not
        InventoryReservation exist = inventoryReservationRepository
                .findById(event.orderId())
                .orElse(null);

        if(exist != null){
            return;
        }

        //determine reservation status
        InventoryStatus status;
        if(inventory == null || inventory.getAvailableQuantity()<event.quantity()){
            status = InventoryStatus.FAILED;
        }else {
            inventory.setAvailableQuantity(
                    inventory.getAvailableQuantity() - event.quantity()
            );
            status = InventoryStatus.RESERVED;
        }

        //save reservation
        InventoryReservation reservation = new InventoryReservation();
        reservation.setOrderId(event.orderId());
        reservation.setProductName(event.productName());
        reservation.setQuantity(event.quantity());
        reservation.setStatus(status);

        inventoryReservationRepository.save(reservation);

       InventoryEvent inventoryEvent = new InventoryEvent(
                event.orderId(),
                event.productName(),
                event.quantity(),
                status
       );
       // save into outbox table.
       saveOutboxEvent(inventoryEvent);

    }

    private void saveOutboxEvent(InventoryEvent event) {
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(
                UUID.randomUUID().toString()
        );
        outboxEvent.setAggregateId(event.orderId());
        outboxEvent.setEventType("InventoryEvent");
        outboxEvent.setTopic("inventory-topic");
        outboxEvent.setPayload(
                objectMapper.writeValueAsString(event)
        );
        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxEventRepository.save(outboxEvent);
    }
}
