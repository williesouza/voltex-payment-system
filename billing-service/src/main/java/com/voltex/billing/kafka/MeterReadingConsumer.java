package com.voltex.billing.kafka;

import com.voltex.billing.domain.BillingRecord;
import com.voltex.billing.repository.BillingRecordRepository;
import com.voltex.billing.service.BillingRuleEngine;
import com.voltex.events.meter.MeterReadingRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MeterReadingConsumer {

    private final BillingRuleEngine ruleEngine;
    private final BillingRecordRepository billingRecordRepository;
    private final BillingComputedProducer producer;

    @KafkaListener(
            topics = "${voltex.kafka.topics.meter-readings}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMeterReadingRegistered(
            @Payload MeterReadingRegisteredEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received MeterReadingRegisteredEvent: installation={} period={} kwh={} [partition={}, offset={}]",
                event.getInstallationId(), event.getPeriod(), event.getConsumptionKwh(), partition, offset);

        // Idempotency: skip if already processed
        if (billingRecordRepository.findByInstallationIdAndPeriod(
                event.getInstallationId(), event.getPeriod()).isPresent()) {
            log.warn("BillingRecord already exists for installation={} period={}, skipping",
                    event.getInstallationId(), event.getPeriod());
            return;
        }

        try {
            BillingRecord record = ruleEngine.compute(event);
            record = billingRecordRepository.save(record);

            var billingEvent = ruleEngine.toEvent(record);
            producer.publishBillingComputed(billingEvent);

            record.setStatus(BillingRecord.BillingStatus.PUBLISHED);
            record.setEventPublished(true);
            billingRecordRepository.save(record);

            log.info("BillingRecord published: id={} total=R${}", record.getId(), record.getTotalAmount());
        } catch (Exception e) {
            log.error("Error computing billing for installation={} period={}: {}",
                    event.getInstallationId(), event.getPeriod(), e.getMessage(), e);
        }
    }
}
