package com.sai.Inventory.repository;

import com.sai.Inventory.entity.OutboxEvent;
import com.sai.Inventory.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String> {
    List<OutboxEvent>
                findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
