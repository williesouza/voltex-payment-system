package com.voltex.meter.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MeterReadingResponse {
    private String id;
    private String installationId;
    private String period;
    private Double previousReadingKwh;
    private Double currentReadingKwh;
    private Double consumptionKwh;
    private String status;
    private LocalDateTime readingDate;
    private LocalDateTime createdAt;
}
