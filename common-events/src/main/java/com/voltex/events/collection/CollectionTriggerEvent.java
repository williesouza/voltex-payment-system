package com.voltex.events.collection;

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
public class CollectionTriggerEvent {
    private String eventId;
    private String invoiceId;
    private String clientId;
    private String installationId;
    private String clientEmail;
    private String clientName;
    private BigDecimal overdueAmount;
    private Integer daysOverdue;         // negative = before due, positive = after

    /**
     * Action type matching CollectionRule:
     * NOTIFY_PRE_DUE, NOTIFY_DUE, NOTIFY_OVERDUE_D3,
     * NOTIFY_OVERDUE_D7, NOTIFY_FORMAL_CUTOFF_D15,
     * SUSPEND_SUPPLY_D30, LEGAL_D60
     */
    private String actionType;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dueDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
