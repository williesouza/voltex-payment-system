package com.voltex.events.notification;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationCommand {
    private String commandId;
    private String sagaId;          // optional — not always saga-driven
    private String invoiceId;
    private String clientId;
    private String clientEmail;
    private String clientName;

    /**
     * Template type:
     * INVOICE_CREATED, PAYMENT_CONFIRMED, PAYMENT_REJECTED,
     * COLLECTION_D_MINUS_5, COLLECTION_D0, COLLECTION_D3,
     * COLLECTION_D7, COLLECTION_D15, COLLECTION_D30_SUSPENSION,
     * SUSPENSION_CONFIRMED, SUPPLY_RESTORED
     */
    private String templateType;
    private Map<String, String> templateParams;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dueDate;
    private BigDecimal amount;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
