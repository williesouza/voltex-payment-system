package com.voltex.suspension.kafka;

import com.voltex.events.suspension.SuspensionCommand;
import com.voltex.events.suspension.SuspensionResponse;
import com.voltex.suspension.domain.SupplyStatus;
import com.voltex.suspension.domain.SuspensionHistory;
import com.voltex.suspension.repository.SupplyStatusRepository;
import com.voltex.suspension.repository.SuspensionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuspensionCommandConsumer {

    private final SupplyStatusRepository supplyRepository;
    private final SuspensionHistoryRepository historyRepository;
    private final SuspensionResponseProducer responseProducer;

    @KafkaListener(topics = "${voltex.kafka.topics.suspension-commands}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onSuspensionCommand(SuspensionCommand command) {
        log.info("Received SuspensionCommand: action={} installationId={}", command.getCommandType(), command.getInstallationId());
        
        try {
            boolean isSuspend = "SUSPEND_SUPPLY".equals(command.getCommandType());
            boolean isRestore = "RESTORE_SUPPLY".equals(command.getCommandType());

            SupplyStatus status = supplyRepository.findById(command.getInstallationId())
                    .orElseGet(() -> SupplyStatus.builder()
                            .installationId(command.getInstallationId())
                            .status("ACTIVE")
                            .lastUpdatedAt(LocalDateTime.now())
                            .build());

            if (isSuspend) {
                status.setStatus("SUSPENDED");
                status.setReason("Non-payment. Invoice ID: " + command.getInvoiceId());
                log.warn("CUTTING OFF SUPPLY for installation {}", command.getInstallationId());
            } else if (isRestore) {
                status.setStatus("ACTIVE");
                status.setReason("Supply restored manually or via compensation. Invoice ID: " + command.getInvoiceId());
                log.info("RESTORING SUPPLY for installation {}", command.getInstallationId());
            }
            status.setLastUpdatedAt(LocalDateTime.now());
            supplyRepository.save(status);

            SuspensionHistory history = SuspensionHistory.builder()
                    .id(UUID.randomUUID().toString())
                    .installationId(command.getInstallationId())
                    .action(command.getCommandType())
                    .sagaId(command.getSagaId())
                    .executedAt(LocalDateTime.now())
                    .reason(status.getReason())
                    .build();
            historyRepository.save(history);

            SuspensionResponse response = SuspensionResponse.builder()
                    .responseId(UUID.randomUUID().toString())
                    .sagaId(command.getSagaId())
                    .installationId(command.getInstallationId())
                    .invoiceId(command.getInvoiceId())
                    .status("SUCCESS")
                    .occurredAt(LocalDateTime.now())
                    .build();
            responseProducer.publishResponse(response);
            
        } catch (Exception e) {
            log.error("Failed to process suspension command: {}", e.getMessage(), e);
            SuspensionResponse errorResponse = SuspensionResponse.builder()
                    .responseId(UUID.randomUUID().toString())
                    .sagaId(command.getSagaId())
                    .installationId(command.getInstallationId())
                    .invoiceId(command.getInvoiceId())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .occurredAt(LocalDateTime.now())
                    .build();
            responseProducer.publishResponse(errorResponse);
        }
    }
}
