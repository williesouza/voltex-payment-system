package com.voltex.invoice.kafka;

import com.voltex.events.invoice.InvoiceCreatedEvent;
import com.voltex.events.invoice.PaymentInitiatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${voltex.kafka.topics.invoice-created}")
    private String invoiceCreatedTopic;

    @Value("${voltex.kafka.topics.payment-initiated}")
    private String paymentInitiatedTopic;

    public void publishInvoiceCreated(InvoiceCreatedEvent event) {
        log.info("Publishing InvoiceCreatedEvent: invoiceId={}", event.getInvoiceId());
        kafkaTemplate.send(invoiceCreatedTopic, event.getClientId(), event);
    }

    public void publishPaymentInitiated(PaymentInitiatedEvent event) {
        log.info("Publishing PaymentInitiatedEvent: invoiceId={} sagaId={}", 
                event.getInvoiceId(), event.getSagaId());
        kafkaTemplate.send(paymentInitiatedTopic, event.getSagaId(), event);
    }
}
