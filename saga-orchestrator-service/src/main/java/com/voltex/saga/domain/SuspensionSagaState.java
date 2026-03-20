package com.voltex.saga.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "suspension_sagas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuspensionSagaState {

    @Id
    @Column(name = "id", length = 50)
    private String id;  // sagaId

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "action", nullable = false, length = 20)
    private String action; // CUTOFF or RESTORE

    @Column(name = "reason", length = 255)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SuspensionSagaStatus status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
