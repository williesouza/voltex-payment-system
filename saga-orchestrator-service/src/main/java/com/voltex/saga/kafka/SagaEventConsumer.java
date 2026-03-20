package com.voltex.saga.kafka;

import com.voltex.events.collection.CollectionTriggerEvent;
import com.voltex.events.fraud.FraudCheckResponse;
import com.voltex.events.invoice.PaymentInitiatedEvent;
import com.voltex.events.notification.NotificationResponse;
import com.voltex.events.payment.PaymentResponse;
import com.voltex.events.suspension.SuspensionResponse;
import com.voltex.saga.service.PaymentSagaOrchestrator;
import com.voltex.saga.service.SuspensionSagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaEventConsumer {

    private final PaymentSagaOrchestrator paymentSaga;
    private final SuspensionSagaOrchestrator suspensionSaga;

    @KafkaListener(topics = "${voltex.kafka.topics.payment-initiated}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentInitiated(PaymentInitiatedEvent event) {
        log.info("Consumed PaymentInitiatedEvent: sagaId={}", event.getSagaId());
        try { paymentSaga.startPaymentSaga(event); }
        catch (Exception e) { log.error("Error starting payment saga: {}", e.getMessage(), e); }
    }

    @KafkaListener(topics = "${voltex.kafka.topics.fraud-responses}", groupId = "${spring.kafka.consumer.group-id}")
    public void onFraudResponse(FraudCheckResponse response) {
        log.info("Consumed FraudCheckResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        try { paymentSaga.handleFraudResponse(response); }
        catch (Exception e) { log.error("Error handling fraud response: {}", e.getMessage(), e); }
    }

    @KafkaListener(topics = "${voltex.kafka.topics.payment-responses}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentResponse(PaymentResponse response) {
        log.info("Consumed PaymentResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        try { paymentSaga.handlePaymentResponse(response); }
        catch (Exception e) { log.error("Error handling payment response: {}", e.getMessage(), e); }
    }

    @KafkaListener(topics = "${voltex.kafka.topics.notification-responses}", groupId = "${spring.kafka.consumer.group-id}")
    public void onNotificationResponse(NotificationResponse response) {
        log.info("Consumed NotificationResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        try { 
            paymentSaga.handleNotificationResponse(response); 
            suspensionSaga.handleNotificationResponse(response);
        } catch (Exception e) { log.error("Error handling notification response: {}", e.getMessage(), e); }
    }

    // --- Suspension Saga Triggers and Responses ---

    @KafkaListener(topics = "${voltex.kafka.topics.collection-trigger}", groupId = "${spring.kafka.consumer.group-id}")
    public void onCollectionTrigger(CollectionTriggerEvent event) {
        log.info("Consumed CollectionTriggerEvent: invoiceId={} action={}", event.getInvoiceId(), event.getActionType());
        if ("SUSPEND_SUPPLY".equals(event.getActionType())) {
            try { suspensionSaga.startSuspensionSaga(event); }
            catch (Exception e) { log.error("Error starting suspension saga: {}", e.getMessage(), e); }
        }
    }

    @KafkaListener(topics = "${voltex.kafka.topics.suspension-responses}", groupId = "${spring.kafka.consumer.group-id}")
    public void onSuspensionResponse(SuspensionResponse response) {
        log.info("Consumed SuspensionResponse: sagaId={} status={}", response.getSagaId(), response.getStatus());
        try { suspensionSaga.handleSuspensionResponse(response); }
        catch (Exception e) { log.error("Error handling suspension response: {}", e.getMessage(), e); }
    }
}
