package com.voltex.collection.kafka;

import com.voltex.events.collection.CollectionTriggerEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollectionTriggerProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.collection-trigger}")
    private String triggerTopic;

    public void triggerRule(CollectionTriggerEvent event) {
        log.info("Triggering Collection Rule: invoiceId={} action={}", event.getInvoiceId(), event.getActionType());
        kafkaTemplate.send(triggerTopic, event.getInvoiceId(), event);
    }
}
