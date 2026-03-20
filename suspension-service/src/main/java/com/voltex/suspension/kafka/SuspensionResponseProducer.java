package com.voltex.suspension.kafka;

import com.voltex.events.suspension.SuspensionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuspensionResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.suspension-responses}")
    private String suspensionResponsesTopic;

    public void publishResponse(SuspensionResponse response) {
        log.info("Publishing SuspensionResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        kafkaTemplate.send(suspensionResponsesTopic, response.getSagaId(), response);
    }
}
