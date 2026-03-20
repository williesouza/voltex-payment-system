package com.voltex.payment.kafka;

import com.voltex.events.payment.PaymentCommand;
import com.voltex.payment.service.PaymentProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaCommandConsumer {

    private final PaymentProcessor paymentProcessor;

    @KafkaListener(topics = "${voltex.kafka.topics.payment-commands}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentCommand(PaymentCommand command) {
        log.info("Received PaymentCommand: sagaId={} action={}", command.getSagaId(), command.getCommandType());
        try {
            paymentProcessor.processCommand(command);
        } catch (Exception e) {
            log.error("Failed to process payment command for sagaId={}: {}", command.getSagaId(), e.getMessage(), e);
        }
    }
}
