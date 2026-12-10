package com.sai.payment_service.repository;

import com.sai.payment_service.entity.OutboxEvent;
import com.sai.payment_service.entity.Payment;
import com.sai.payment_service.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent,String> {
    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
