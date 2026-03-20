package com.voltex.meter.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "installations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Installation {

    @Id
    @Column(name = "id", length = 50)
    private String id;                    // e.g. "UC-001"

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "client_email", nullable = false)
    private String clientEmail;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "state", nullable = false, length = 2)
    private String state;                 // UF — SP, RJ, MG...

    @Enumerated(EnumType.STRING)
    @Column(name = "consumer_class", nullable = false)
    private ConsumerClass consumerClass;  // RESIDENTIAL, COMMERCIAL, INDUSTRIAL

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InstallationStatus status;

    @Column(name = "billing_day", nullable = false)
    private Integer billingDay;           // day of month for due date

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ConsumerClass {
        RESIDENTIAL, COMMERCIAL, INDUSTRIAL
    }

    public enum InstallationStatus {
        ACTIVE, SUSPENDED, CANCELLED
    }
}
