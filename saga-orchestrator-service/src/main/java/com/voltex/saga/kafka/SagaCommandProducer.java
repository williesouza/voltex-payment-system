package com.voltex.saga.kafka;

import com.voltex.events.fraud.FraudCheckCommand;
import com.voltex.events.notification.NotificationCommand;
import com.voltex.events.payment.PaymentCommand;
import com.voltex.events.suspension.SuspensionCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaCommandProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.fraud-commands}")
    private String fraudCommandsTopic;

    @Value("${voltex.kafka.topics.payment-commands}")
    private String paymentCommandsTopic;

    @Value("${voltex.kafka.topics.notification-commands}")
    private String notificationCommandsTopic;

    @Value("${voltex.kafka.topics.suspension-commands}")
    private String suspensionCommandsTopic;

    @Value("${voltex.kafka.topics.saga-payment-done}")
    private String sagaPaymentDoneTopic;

    public void sendFraudCommand(FraudCheckCommand command) {
        log.info("Sending FraudCheckCommand: sagaId={} action={}", command.getSagaId(), command.getCommandType());
        kafkaTemplate.send(fraudCommandsTopic, command.getSagaId(), command);
    }

    public void sendPaymentCommand(PaymentCommand command) {
        log.info("Sending PaymentCommand: sagaId={} action={}", command.getSagaId(), command.getCommandType());
        kafkaTemplate.send(paymentCommandsTopic, command.getSagaId(), command);
    }

    public void sendNotificationCommand(NotificationCommand command) {
        log.info("Sending NotificationCommand: sagaId={} type={}", command.getSagaId(), command.getTemplateType());
        kafkaTemplate.send(notificationCommandsTopic, command.getSagaId(), command);
    }

    public void sendSuspensionCommand(SuspensionCommand command) {
        log.info("Sending SuspensionCommand: sagaId={} action={}", command.getSagaId(), command.getCommandType());
        kafkaTemplate.send(suspensionCommandsTopic, command.getSagaId(), command);
    }

    public void publishSagaCompleted(com.voltex.events.saga.PaymentSagaCompletedEvent event) {
        log.info("Publishing PaymentSagaCompletedEvent: sagaId={} status={}", event.getSagaId(), event.getStatus());
        kafkaTemplate.send(sagaPaymentDoneTopic, event.getSagaId(), event);
    }
}
