package com.voltex.suspension.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "suspension_history")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SuspensionHistory {

    @Id
    private String id;

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(nullable = false)
    private String action;

    @Column(name = "saga_id")
    private String sagaId;

    @Column(name = "executed_at", nullable = false)
    private LocalDateTime executedAt;

    private String reason;
}
