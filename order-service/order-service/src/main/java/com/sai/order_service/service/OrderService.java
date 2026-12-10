package com.sai.order_service.service;

import com.sai.order_service.dto.InventoryEvent;
import com.sai.order_service.dto.OrderCreatedEvent;
import com.sai.order_service.dto.OrderRequestDTO;
import com.sai.order_service.dto.PaymentEvent;
import com.sai.order_service.entity.Order;
import com.sai.order_service.entity.OutboxEvent;
import com.sai.order_service.enums.InventoryStatus;
import com.sai.order_service.enums.OrderStatus;
import com.sai.order_service.enums.OutboxStatus;
import com.sai.order_service.enums.PaymentStatus;
import com.sai.order_service.repository.OrderRepository;
import com.sai.order_service.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Order createOrder(OrderRequestDTO requestDTO){

        if (requestDTO.quantity() == null ||
                requestDTO.quantity() <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setProductName(requestDTO.productName());
        order.setAmount(requestDTO.amount());
        order.setQuantity(requestDTO.quantity());
        order.setStatus(OrderStatus.PENDING);

        orderRepository.save(order);

        // Step 2: Create Kafka event
        OrderCreatedEvent event = new OrderCreatedEvent(
                order.getOrderId(),
                order.getProductName(),
                order.getAmount(),
                order.getQuantity()
        );

        // store in outbox event
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(UUID.randomUUID().toString());
        outboxEvent.setAggregateId(order.getOrderId());
        outboxEvent.setEventType("OrderCreatedEvent");
        outboxEvent.setTopic("orders-topic");

        outboxEvent.setPayload(
                objectMapper.writeValueAsString(event)
        );

        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEvent.setCreatedAt(LocalDateTime.now());

        // Step 4: Save outbox event
        outboxEventRepository.save(outboxEvent);

        return order;
    }

    @Transactional
    public void updateOrderStatus(PaymentEvent event){
       Order order = orderRepository.findById(event.orderId())
               .orElseThrow(()-> new RuntimeException("Order not found"));

       //avoid the duplicate event
       if(order.getStatus()!= OrderStatus.PENDING){
           return;
       }

        if (event.status() == PaymentStatus.FAILED ||
                event.status() == PaymentStatus.REFUNDED) {

            order.setStatus(OrderStatus.CANCELLED);
        }
    }

    @Transactional
    public void handleInventoryResult(InventoryEvent event){
       Order order = orderRepository.findById(event.orderId())
               .orElseThrow(() ->
                       new RuntimeException("Order not found")
               );

       if(order.getStatus() != OrderStatus.PENDING){
          return;
       }
       if(event.status() == InventoryStatus.RESERVED){
           order.setStatus(OrderStatus.CONFIRMED);
       }
    }

}
