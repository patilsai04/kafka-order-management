package com.sai.payment_service.repository;

import com.sai.payment_service.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p FROM Payment p
    WHERE p.orderId = :orderId
    """)
    Optional<Payment> findByOrderIdForUpdate(
            @Param("orderId") String orderId
    );

    Optional<Payment> findByOrderId(String orderId);
}
