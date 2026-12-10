package com.sai.Inventory.repository;

import com.sai.Inventory.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

public interface InventoryReservationRepository extends
        JpaRepository<InventoryReservation, String> {
}
