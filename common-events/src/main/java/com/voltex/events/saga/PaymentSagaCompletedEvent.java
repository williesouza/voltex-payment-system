package com.voltex.events.saga;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentSagaCompletedEvent {
    private String eventId;
    private String sagaId;
    private String invoiceId;
    private SagaStatus status; // SUCCESS or FAILED
    private String errorMessage;
    private LocalDateTime occurredAt;

    public enum SagaStatus {
        SUCCESS,
        FAILED
    }
}
