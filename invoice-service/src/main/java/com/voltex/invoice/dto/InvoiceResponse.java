package com.voltex.invoice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class InvoiceResponse {
    private String id;
    private String installationId;
    private String clientId;
    private String period;
    private Double consumptionKwh;
    private BigDecimal baseAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String tariffBand;
    private String barcodeNumber;
    private LocalDateTime dueDate;
    private String status;
    private String currentSagaId;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
