package com.voltex.saga.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_sagas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSagaState {

    @Id
    @Column(name = "id", length = 50)
    private String id;  // Uses the sagaId from the event

    @Column(name = "invoice_id", nullable = false)
    private String invoiceId;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_method", nullable = false, length = 20)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentSagaStatus status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
