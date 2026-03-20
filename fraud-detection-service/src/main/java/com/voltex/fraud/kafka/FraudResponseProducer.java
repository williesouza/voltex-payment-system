package com.voltex.fraud.kafka;

import com.voltex.events.fraud.FraudCheckResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FraudResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.fraud-responses}")
    private String fraudResponsesTopic;

    public void publishResponse(FraudCheckResponse response) {
        log.info("Publishing FraudCheckResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        kafkaTemplate.send(fraudResponsesTopic, response.getSagaId(), response);
    }
}
