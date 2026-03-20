package com.voltex.saga.repository;

import com.voltex.saga.domain.PaymentSagaState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentSagaRepository extends JpaRepository<PaymentSagaState, String> {
    List<PaymentSagaState> findByStatusAndUpdatedAtBefore(com.voltex.saga.domain.PaymentSagaStatus status, LocalDateTime threshold);
}
