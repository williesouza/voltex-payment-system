package com.voltex.payment.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransaction {

    @Id
    @Column(name = "id", length = 50)
    private String id;  // External id or UUID

    @Column(name = "saga_id", nullable = false, unique = true)
    private String sagaId;  // For idempotency

    @Column(name = "invoice_id", nullable = false)
    private String invoiceId;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TransactionStatus status;

    @Column(name = "gateway_reference_id")
    private String gatewayReferenceId;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PaymentMethod {
        PIX, BOLETO, CREDIT_CARD, DEBIT
    }

    public enum TransactionStatus {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}
