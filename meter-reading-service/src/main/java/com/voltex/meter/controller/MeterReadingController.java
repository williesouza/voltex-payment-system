package com.voltex.meter.controller;

import com.voltex.meter.dto.MeterReadingResponse;
import com.voltex.meter.dto.RegisterReadingRequest;
import com.voltex.meter.service.MeterReadingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
public class MeterReadingController {

    private final MeterReadingService service;

    @PostMapping
    public ResponseEntity<MeterReadingResponse> register(@Valid @RequestBody RegisterReadingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerReading(request));
    }

    @GetMapping("/{installationId}")
    public ResponseEntity<List<MeterReadingResponse>> getReadings(@PathVariable String installationId) {
        return ResponseEntity.ok(service.getReadings(installationId));
    }
}
