package com.voltex.events.payment;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCommand {
    private String commandId;
    private String sagaId;
    private String invoiceId;
    private String clientId;
    private BigDecimal amount;
    private String paymentMethod;      // PIX, BOLETO, CREDIT_CARD, DEBIT
    private String commandType;        // EXECUTE_PAYMENT, REFUND_PAYMENT
    private String idempotencyKey;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
