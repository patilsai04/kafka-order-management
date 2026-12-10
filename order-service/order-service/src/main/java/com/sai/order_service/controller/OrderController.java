package com.sai.order_service.controller;

import com.sai.order_service.dto.OrderCreatedEvent;
import com.sai.order_service.dto.OrderRequestDTO;
import com.sai.order_service.entity.Order;
import com.sai.order_service.service.OrderProducerService;
import com.sai.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderProducerService orderProducerService;
    private final OrderService orderService;

    public OrderController(OrderProducerService orderProducerService, OrderService orderService) {
        this.orderProducerService = orderProducerService;
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<String> CreateOrder(@RequestBody OrderRequestDTO requestDTO){

          orderService.createOrder(requestDTO);

//        OrderCreatedEvent event = new OrderCreatedEvent(
//                order.getOrderId(),
//                order.getProductName(),
//                order.getAmount(),
//                order.getQuantity()
//        );
//        orderProducerService.publishOrder(event);
//
        return ResponseEntity.accepted()
                .body("Order event submitted for the publishing..");
    }
}
