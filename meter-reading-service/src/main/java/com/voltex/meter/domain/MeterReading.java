package com.voltex.meter.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "meter_readings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"installation_id", "period"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeterReading {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "period", nullable = false, length = 7)
    private String period;              // "2026-03"

    @Column(name = "previous_reading_kwh", nullable = false)
    private Double previousReadingKwh;

    @Column(name = "current_reading_kwh", nullable = false)
    private Double currentReadingKwh;

    @Column(name = "consumption_kwh", nullable = false)
    private Double consumptionKwh;

    @Column(name = "reading_date", nullable = false)
    private LocalDateTime readingDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReadingStatus status;

    @Column(name = "event_published")
    private Boolean eventPublished;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public enum ReadingStatus {
        REGISTERED, PROCESSED, ERROR
    }
}
