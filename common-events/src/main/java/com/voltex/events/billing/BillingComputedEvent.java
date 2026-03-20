package com.voltex.events.billing;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingComputedEvent {
    private String eventId;
    private String installationId;
    private String clientId;
    private String period;

    private Double consumptionKwh;
    private BigDecimal baseRate;          // tarifa base R$/kWh
    private BigDecimal bandSurcharge;     // adicional bandeira R$/kWh
    private String tariffBand;            // GREEN, YELLOW, RED1, RED2

    private BigDecimal baseAmount;        // consumo × tarifa
    private BigDecimal taxAmount;         // total impostos
    private BigDecimal totalAmount;       // valor final da fatura
    private BigDecimal icms;
    private BigDecimal pis;
    private BigDecimal cofins;
    private BigDecimal cip;

    private List<BillingLineItem> lineItems;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dueDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BillingLineItem {
        private String description;
        private BigDecimal quantity;
        private String unit;
        private BigDecimal unitPrice;
        private BigDecimal total;
    }
}
