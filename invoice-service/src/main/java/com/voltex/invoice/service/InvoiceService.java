package com.voltex.invoice.service;

import com.voltex.events.billing.BillingComputedEvent;
import com.voltex.events.invoice.InvoiceCreatedEvent;
import com.voltex.events.invoice.PaymentInitiatedEvent;
import com.voltex.invoice.domain.Invoice;
import com.voltex.invoice.domain.InvoiceItem;
import com.voltex.invoice.exception.BusinessException;
import com.voltex.invoice.exception.ResourceNotFoundException;
import com.voltex.invoice.kafka.InvoiceEventProducer;
import com.voltex.invoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceEventProducer eventProducer;
    private final BarcodeService barcodeService;

    /**
     * Creates an Invoice from a BillingComputedEvent.
     * Called by Kafka consumer upon receiving billing event.
     */
    @Transactional
    public Invoice createFromBilling(BillingComputedEvent event) {
        // Idempotency check
        if (invoiceRepository.findByInstallationIdAndPeriod(
                event.getInstallationId(), event.getPeriod()).isPresent()) {
            log.warn("Invoice already exists for installation={} period={}", 
                    event.getInstallationId(), event.getPeriod());
            return null;
        }

        Invoice invoice = Invoice.builder()
                .installationId(event.getInstallationId())
                .clientId(event.getClientId())
                .clientEmail("client@voltex.com")   // would come from client service in production
                .clientName("Cliente " + event.getClientId())
                .period(event.getPeriod())
                .consumptionKwh(event.getConsumptionKwh())
                .baseAmount(event.getBaseAmount())
                .taxAmount(event.getTaxAmount())
                .totalAmount(event.getTotalAmount())
                .tariffBand(event.getTariffBand())
                .barcodeNumber(barcodeService.generate())
                .dueDate(event.getDueDate())
                .status(Invoice.InvoiceStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .build();

        // Build line items
        if (event.getLineItems() != null) {
            List<InvoiceItem> items = event.getLineItems().stream().map(li ->
                    InvoiceItem.builder()
                            .invoice(invoice)
                            .description(li.getDescription())
                            .quantity(li.getQuantity())
                            .unit(li.getUnit())
                            .unitPrice(li.getUnitPrice())
                            .total(li.getTotal())
                            .build()
            ).collect(Collectors.toList());
            invoice.setItems(items);
        }

        Invoice saved = invoiceRepository.save(invoice);
        log.info("Invoice created: id={} installation={} period={} total=R${}",
                saved.getId(), saved.getInstallationId(), saved.getPeriod(), saved.getTotalAmount());

        // Publish invoice created event (for notification)
        InvoiceCreatedEvent createdEvent = InvoiceCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .invoiceId(saved.getId())
                .installationId(saved.getInstallationId())
                .clientId(saved.getClientId())
                .period(saved.getPeriod())
                .totalAmount(saved.getTotalAmount())
                .barcodeNumber(saved.getBarcodeNumber())
                .dueDate(saved.getDueDate())
                .occurredAt(LocalDateTime.now())
                .build();
        eventProducer.publishInvoiceCreated(createdEvent);

        return saved;
    }

    /**
     * Initiates payment for an invoice — triggers the Saga.
     */
    @Transactional
    public String initiatePayment(String invoiceId, String paymentMethod) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));

        if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new BusinessException("Invoice already paid");
        }
        if (invoice.getStatus() == Invoice.InvoiceStatus.PAYMENT_PENDING) {
            throw new BusinessException("Payment already in progress for this invoice");
        }
        if (invoice.getStatus() == Invoice.InvoiceStatus.CANCELLED) {
            throw new BusinessException("Invoice is cancelled");
        }

        String sagaId = UUID.randomUUID().toString();
        invoice.setStatus(Invoice.InvoiceStatus.PAYMENT_PENDING);
        invoice.setCurrentSagaId(sagaId);
        invoice.setUpdatedAt(LocalDateTime.now());
        invoiceRepository.save(invoice);

        PaymentInitiatedEvent event = PaymentInitiatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .invoiceId(invoiceId)
                .clientId(invoice.getClientId())
                .installationId(invoice.getInstallationId())
                .amount(invoice.getTotalAmount())
                .paymentMethod(paymentMethod)
                .idempotencyKey(sagaId)
                .occurredAt(LocalDateTime.now())
                .build();

        eventProducer.publishPaymentInitiated(event);
        log.info("Payment initiated: invoiceId={} sagaId={} method={}", invoiceId, sagaId, paymentMethod);

        return sagaId;
    }

    @Transactional
    public void markAsPaid(String invoiceId) {
        invoiceRepository.findById(invoiceId).ifPresent(inv -> {
            if (inv.getStatus() == Invoice.InvoiceStatus.PAID) {
                log.info("Invoice {} already PAID, ignoring event.", invoiceId);
                return;
            }
            inv.setStatus(Invoice.InvoiceStatus.PAID);
            inv.setPaidAt(LocalDateTime.now());
            inv.setUpdatedAt(LocalDateTime.now());
            inv.setCurrentSagaId(null);
            invoiceRepository.save(inv);
            log.info("Invoice marked as PAID: {}", invoiceId);
        });
    }

    @Transactional
    public void revertToPending(String invoiceId) {
        invoiceRepository.findById(invoiceId).ifPresent(inv -> {
            if (inv.getStatus() == Invoice.InvoiceStatus.OPEN || inv.getStatus() == Invoice.InvoiceStatus.OVERDUE) {
                log.info("Invoice {} already OPEN/OVERDUE, ignoring event.", invoiceId);
                return;
            }
            inv.setStatus(LocalDateTime.now().isAfter(inv.getDueDate())
                    ? Invoice.InvoiceStatus.OVERDUE : Invoice.InvoiceStatus.OPEN);
            inv.setCurrentSagaId(null);
            inv.setUpdatedAt(LocalDateTime.now());
            invoiceRepository.save(inv);
            log.info("Invoice reverted to OPEN/OVERDUE: {}", invoiceId);
        });
    }

    @Transactional
    public void markAsOverdue(String invoiceId) {
        invoiceRepository.findById(invoiceId).ifPresent(inv -> {
            if (inv.getStatus() == Invoice.InvoiceStatus.OPEN) {
                inv.setStatus(Invoice.InvoiceStatus.OVERDUE);
                inv.setUpdatedAt(LocalDateTime.now());
                invoiceRepository.save(inv);
            }
        });
    }

    @Transactional(readOnly = true)
    public Invoice getById(String invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));
    }

    @Transactional(readOnly = true)
    public List<Invoice> getByClient(String clientId, String status, String period) {
        if (status != null) {
            return invoiceRepository.findByClientIdAndStatus(clientId,
                    Invoice.InvoiceStatus.valueOf(status.toUpperCase()));
        }
        if (period != null) {
            return invoiceRepository.findByClientIdAndPeriod(clientId, period);
        }
        return invoiceRepository.findByClientIdOrderByDueDateDesc(clientId);
    }
}
