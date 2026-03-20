package com.voltex.meter.kafka;

import com.voltex.events.meter.MeterReadingRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MeterReadingProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.meter-readings}")
    private String meterReadingsTopic;

    public void publishMeterReadingRegistered(MeterReadingRegisteredEvent event) {
        log.info("Publishing MeterReadingRegisteredEvent for installation={} period={}",
                event.getInstallationId(), event.getPeriod());
        kafkaTemplate.send(meterReadingsTopic, event.getInstallationId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish MeterReadingRegisteredEvent: {}", ex.getMessage());
                    } else {
                        log.info("MeterReadingRegisteredEvent published to partition={} offset={}",
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
