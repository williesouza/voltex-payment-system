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
public class PaymentResponse {
    private String responseId;
    private String sagaId;
    private String invoiceId;
    private String clientId;
    private String paymentId;
    private BigDecimal amount;
    private String paymentMethod;
    private String status;             // SUCCESS, FAILED, REFUNDED
    private String errorCode;
    private String errorMessage;
    // Payment method specific fields
    private String pixQrCode;
    private String boletoBarcode;
    private String boletoDigitableLine;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
