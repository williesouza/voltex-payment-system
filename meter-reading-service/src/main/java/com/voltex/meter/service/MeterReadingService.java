package com.voltex.meter.service;

import com.voltex.events.meter.MeterReadingRegisteredEvent;
import com.voltex.meter.domain.Installation;
import com.voltex.meter.domain.MeterReading;
import com.voltex.meter.dto.MeterReadingResponse;
import com.voltex.meter.dto.RegisterReadingRequest;
import com.voltex.meter.exception.BusinessException;
import com.voltex.meter.kafka.MeterReadingProducer;
import com.voltex.meter.repository.InstallationRepository;
import com.voltex.meter.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository readingRepository;
    private final InstallationRepository installationRepository;
    private final MeterReadingProducer producer;

    @Transactional
    public MeterReadingResponse registerReading(RegisterReadingRequest request) {
        // 1. Validate installation is active
        Installation installation = installationRepository
                .findByIdAndStatus(request.getInstallationId(), Installation.InstallationStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(
                        "Installation not found or not active: " + request.getInstallationId()));

        // 2. Check duplicate for period
        readingRepository.findByInstallationIdAndPeriod(request.getInstallationId(), request.getPeriod())
                .ifPresent(r -> { throw new BusinessException(
                        "Reading already registered for period " + request.getPeriod()); });

        // 3. Get last reading to compute consumption
        double previousKwh = readingRepository
                .findTopByInstallationIdOrderByPeriodDesc(request.getInstallationId())
                .map(MeterReading::getCurrentReadingKwh)
                .orElse(0.0);

        if (request.getCurrentReadingKwh() < previousKwh) {
            throw new BusinessException("Current reading (" + request.getCurrentReadingKwh()
                    + ") cannot be less than previous reading (" + previousKwh + ")");
        }

        double consumption = request.getCurrentReadingKwh() - previousKwh;

        // 4. Persist reading
        MeterReading reading = MeterReading.builder()
                .installationId(request.getInstallationId())
                .period(request.getPeriod())
                .previousReadingKwh(previousKwh)
                .currentReadingKwh(request.getCurrentReadingKwh())
                .consumptionKwh(consumption)
                .readingDate(LocalDateTime.now())
                .status(MeterReading.ReadingStatus.REGISTERED)
                .eventPublished(false)
                .createdAt(LocalDateTime.now())
                .build();

        reading = readingRepository.save(reading);
        log.info("MeterReading saved: id={} installation={} period={} consumption={}kWh",
                reading.getId(), reading.getInstallationId(), reading.getPeriod(), consumption);

        // 5. Publish Kafka event
        MeterReadingRegisteredEvent event = MeterReadingRegisteredEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .installationId(installation.getId())
                .clientId(installation.getClientId())
                .previousReadingKwh(previousKwh)
                .currentReadingKwh(request.getCurrentReadingKwh())
                .consumptionKwh(consumption)
                .period(request.getPeriod())
                .consumerClass(installation.getConsumerClass().name())
                .state(installation.getState())
                .readingDate(reading.getReadingDate())
                .occurredAt(LocalDateTime.now())
                .build();

        producer.publishMeterReadingRegistered(event);

        reading.setStatus(MeterReading.ReadingStatus.PROCESSED);
        reading.setEventPublished(true);
        readingRepository.save(reading);

        return toResponse(reading);
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> getReadings(String installationId) {
        return readingRepository.findByInstallationIdOrderByPeriodDesc(installationId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private MeterReadingResponse toResponse(MeterReading r) {
        return MeterReadingResponse.builder()
                .id(r.getId())
                .installationId(r.getInstallationId())
                .period(r.getPeriod())
                .previousReadingKwh(r.getPreviousReadingKwh())
                .currentReadingKwh(r.getCurrentReadingKwh())
                .consumptionKwh(r.getConsumptionKwh())
                .status(r.getStatus().name())
                .readingDate(r.getReadingDate())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
