package com.voltex.meter.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterReadingRequest {

    @NotBlank(message = "installationId is required")
    private String installationId;

    @NotNull(message = "currentReadingKwh is required")
    @Positive(message = "currentReadingKwh must be positive")
    private Double currentReadingKwh;

    @NotBlank(message = "period is required (format: yyyy-MM)")
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "period must be in format yyyy-MM")
    private String period;
}
