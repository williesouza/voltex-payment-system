package com.voltex.invoice.kafka;

import com.voltex.events.saga.PaymentSagaCompletedEvent;
import com.voltex.invoice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentSagaCompletedConsumer {

    private final InvoiceService invoiceService;

    @KafkaListener(
            topics = "${voltex.kafka.topics.saga-payment-done}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onSagaCompleted(@Payload PaymentSagaCompletedEvent event) {
        log.info("Received PaymentSagaCompletedEvent: sagaId={} status={} invoiceId={}",
                event.getSagaId(), event.getStatus(), event.getInvoiceId());

        try {
            if (event.getStatus() == PaymentSagaCompletedEvent.SagaStatus.SUCCESS) {
                invoiceService.markAsPaid(event.getInvoiceId());
            } else {
                log.warn("Saga failed for invoice {}: {}", event.getInvoiceId(), event.getErrorMessage());
                invoiceService.revertToPending(event.getInvoiceId());
            }
        } catch (Exception e) {
            log.error("Failed to process saga completion event: {}", e.getMessage(), e);
        }
    }
}
