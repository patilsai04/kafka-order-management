package com.sai.order_service.repository;

import com.sai.order_service.entity.OutboxEvent;
import com.sai.order_service.enums.OutboxStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, String> {

    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(
            OutboxStatus status
    );
}