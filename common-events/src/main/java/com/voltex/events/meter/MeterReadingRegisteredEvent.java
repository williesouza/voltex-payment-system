package com.voltex.events.meter;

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
public class MeterReadingRegisteredEvent {
    private String eventId;
    private String installationId;
    private String clientId;
    private Double previousReadingKwh;
    private Double currentReadingKwh;
    private Double consumptionKwh;
    private String period;           // "2026-03"
    private String consumerClass;    // RESIDENTIAL, COMMERCIAL, INDUSTRIAL
    private String state;            // SP, RJ, MG...

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime readingDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime occurredAt;
}
