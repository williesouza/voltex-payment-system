package com.voltex.notification.kafka;

import com.voltex.events.notification.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.notification-responses}")
    private String notificationResponsesTopic;

    public void publishResponse(NotificationResponse response) {
        log.info("Publishing NotificationResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        kafkaTemplate.send(notificationResponsesTopic, response.getSagaId(), response);
    }
}
