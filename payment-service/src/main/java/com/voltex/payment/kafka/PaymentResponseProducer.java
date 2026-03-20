package com.voltex.payment.kafka;

import com.voltex.events.payment.PaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.payment-responses}")
    private String paymentResponsesTopic;

    public void publishResponse(PaymentResponse response) {
        log.info("Publishing PaymentResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        kafkaTemplate.send(paymentResponsesTopic, response.getSagaId(), response);
    }
}
