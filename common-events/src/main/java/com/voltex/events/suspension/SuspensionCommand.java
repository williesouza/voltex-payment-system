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
public class SuspensionCommand {
    private String commandId;
    private String sagaId;
    private String invoiceId;
    private String clientId;
    private String installationId;
    private String clientEmail;
    private String clientName;
    private String commandType;    // SUSPEND_SUPPLY, RESTORE_SUPPLY

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
