package com.voltex.events.fraud;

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
public class FraudCheckCommand {
    private String commandId;
    private String sagaId;
    private String invoiceId;
    private String clientId;
    private BigDecimal amount;
    private String paymentMethod;
    private String commandType;        // CHECK_FRAUD, RELEASE_FRAUD_HOLD

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
