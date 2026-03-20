package com.voltex.events.suspension;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuspensionResponse {
    private String responseId;
    private String sagaId;
    private String invoiceId;
    private String installationId;
    private String status;         // SUCCESS, FAILED
    private String commandType;    // SUSPEND_SUPPLY, RESTORE_SUPPLY
    private String errorMessage;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
