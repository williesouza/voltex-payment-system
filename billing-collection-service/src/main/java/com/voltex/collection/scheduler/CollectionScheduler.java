package com.voltex.collection.scheduler;

import com.voltex.collection.client.InvoiceClient;
import com.voltex.collection.domain.CollectionEvent;
import com.voltex.collection.domain.CollectionRule;
import com.voltex.collection.dto.InvoiceDTO;
import com.voltex.collection.kafka.CollectionTriggerProducer;
import com.voltex.collection.repository.CollectionEventRepository;
import com.voltex.collection.repository.CollectionRuleRepository;
import com.voltex.events.collection.CollectionTriggerEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollectionScheduler {

    private final InvoiceClient invoiceClient;
    private final CollectionRuleRepository ruleRepository;
    private final CollectionEventRepository eventRepository;
    private final CollectionTriggerProducer triggerProducer;

    @Scheduled(fixedRate = 3600000) // Runs every hour
    @Transactional
    public void evaluateCollectionRules() {
        log.info("Starting collection evaluation cycle...");
        List<CollectionRule> rules = ruleRepository.findAll();
        List<InvoiceDTO> invoices = invoiceClient.getTargetInvoices();
        
        if (invoices == null || invoices.isEmpty()) {
            log.info("No targets to process.");
            return;
        }

        LocalDate today = LocalDate.now();

        for (InvoiceDTO invoice : invoices) {
            if (invoice.getDueDate() == null) continue;

            long daysOffset = ChronoUnit.DAYS.between(invoice.getDueDate(), today);

            // Find applicable rule for this exact offset day
            for (CollectionRule rule : rules) {
                if (rule.getDaysOffset() == daysOffset) {
                    processRuleForInvoice(invoice, rule, (int) daysOffset);
                }
            }
        }
        log.info("Finished collection evaluation cycle.");
    }

    private void processRuleForInvoice(InvoiceDTO invoice, CollectionRule rule, int daysOverdue) {
        boolean alreadyFired = eventRepository.existsByInvoiceIdAndRuleId(invoice.getId(), rule.getId());
        if (alreadyFired) {
            return;
        }

        log.info("Firing rule '{}' for invoice {}", rule.getActionType(), invoice.getId());

        CollectionEvent dbEvent = CollectionEvent.builder()
                .id(UUID.randomUUID().toString())
                .invoiceId(invoice.getId())
                .rule(rule)
                .executedAt(LocalDateTime.now())
                .build();
        eventRepository.save(dbEvent);

        CollectionTriggerEvent kafkaEvent = CollectionTriggerEvent.builder()
                .eventId(dbEvent.getId())
                .invoiceId(invoice.getId())
                .clientId(invoice.getClientId())
                .installationId(invoice.getInstallationId())
                .clientEmail(invoice.getClientEmail())
                .clientName(invoice.getClientName())
                .overdueAmount(invoice.getTotalAmount())
                .daysOverdue(daysOverdue)
                .actionType(rule.getActionType())
                .dueDate(invoice.getDueDate() != null ? invoice.getDueDate().atStartOfDay() : null)
                .occurredAt(LocalDateTime.now())
                .build();
        
        triggerProducer.triggerRule(kafkaEvent);
    }
}
