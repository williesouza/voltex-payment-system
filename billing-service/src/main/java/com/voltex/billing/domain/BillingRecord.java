package com.voltex.billing.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * BillingRecord — result of applying billing rules to a meter reading.
 * One per (installationId, period).
 */
@Entity
@Table(name = "billing_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"installation_id", "period"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "period", nullable = false, length = 7)
    private String period;

    @Column(name = "consumption_kwh", nullable = false)
    private Double consumptionKwh;

    @Column(name = "base_rate", nullable = false, precision = 10, scale = 6)
    private BigDecimal baseRate;

    @Column(name = "band_surcharge", nullable = false, precision = 10, scale = 6)
    private BigDecimal bandSurcharge;

    @Column(name = "tariff_band", nullable = false, length = 10)
    private String tariffBand;

    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "icms", nullable = false, precision = 10, scale = 2)
    private BigDecimal icms;

    @Column(name = "pis", nullable = false, precision = 10, scale = 2)
    private BigDecimal pis;

    @Column(name = "cofins", nullable = false, precision = 10, scale = 2)
    private BigDecimal cofins;

    @Column(name = "cip", nullable = false, precision = 10, scale = 2)
    private BigDecimal cip;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BillingStatus status;

    @Column(name = "event_published", nullable = false)
    private Boolean eventPublished;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public enum BillingStatus {
        COMPUTED, PUBLISHED, ERROR
    }
}
