package com.voltex.billing.kafka;

import com.voltex.events.billing.BillingComputedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingComputedProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.billing-computed}")
    private String billingComputedTopic;

    public void publishBillingComputed(BillingComputedEvent event) {
        log.info("Publishing BillingComputedEvent: installation={} period={} total={}",
                event.getInstallationId(), event.getPeriod(), event.getTotalAmount());
        kafkaTemplate.send(billingComputedTopic, event.getInstallationId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish BillingComputedEvent: {}", ex.getMessage());
                    } else {
                        log.info("BillingComputedEvent published successfully");
                    }
                });
    }
}
