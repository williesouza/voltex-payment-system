package com.voltex.invoice.kafka;

import com.voltex.events.billing.BillingComputedEvent;
import com.voltex.invoice.service.InvoiceService;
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
public class BillingComputedConsumer {

    private final InvoiceService invoiceService;

    @KafkaListener(
            topics = "${voltex.kafka.topics.billing-computed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onBillingComputed(
            @Payload BillingComputedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received BillingComputedEvent: installation={} period={} total=R${} [partition={}, offset={}]",
                event.getInstallationId(), event.getPeriod(), event.getTotalAmount(), partition, offset);

        try {
            invoiceService.createFromBilling(event);
        } catch (Exception e) {
            log.error("Failed to create invoice from billing event: {}", e.getMessage(), e);
        }
    }
}
