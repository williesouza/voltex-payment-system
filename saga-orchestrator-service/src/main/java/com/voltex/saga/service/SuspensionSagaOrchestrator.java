package com.voltex.saga.service;

import com.voltex.events.collection.CollectionTriggerEvent;
import com.voltex.events.notification.NotificationCommand;
import com.voltex.events.notification.NotificationResponse;
import com.voltex.events.suspension.SuspensionCommand;
import com.voltex.events.suspension.SuspensionResponse;
import com.voltex.saga.domain.SuspensionSagaState;
import com.voltex.saga.domain.SuspensionSagaStatus;
import com.voltex.saga.kafka.SagaCommandProducer;
import com.voltex.saga.repository.SuspensionSagaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Orchestrates the Suspension Saga (Cutoff logic).
 * Started by a CollectionTriggerEvent (D+30 rule).
 * Happy Path: STARTED -> AWAITING_NOTIFICATION (Notice sent) -> NOTIFICATION_SENT -> AWAITING_SUSPENSION -> SUSPENSION_COMPLETED -> COMPLETED
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SuspensionSagaOrchestrator {

    private final SuspensionSagaRepository sagaRepository;
    private final SagaCommandProducer commandProducer;

    @Transactional
    public void startSuspensionSaga(CollectionTriggerEvent event) {
        String sagaId = UUID.randomUUID().toString();
        
        SuspensionSagaState state = SuspensionSagaState.builder()
                .id(sagaId)
                .installationId(event.getInstallationId())
                .clientId(event.getClientId())
                .action("CUTOFF")
                .reason(event.getActionType())
                .status(SuspensionSagaStatus.STARTED)
                .createdAt(LocalDateTime.now())
                .build();

        sagaRepository.save(state);
        log.info("Suspension saga started: id={} installation={}", sagaId, event.getInstallationId());

        requestPreSuspensionNotice(state);
    }

    private void requestPreSuspensionNotice(SuspensionSagaState state) {
        state.setStatus(SuspensionSagaStatus.AWAITING_NOTIFICATION);
        state.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(state);

        NotificationCommand cmd = NotificationCommand.builder()
                .commandId(UUID.randomUUID().toString())
                .sagaId(state.getId())
                .clientId(state.getClientId())
                .templateType("SUSPENSION_NOTICE")
                .clientEmail("client@voltex.com")
                .templateParams(Map.of("installationId", state.getInstallationId(), "reason", state.getReason()))
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendNotificationCommand(cmd);
    }

    @Transactional
    public void handleNotificationResponse(NotificationResponse response) {
        SuspensionSagaState state = sagaRepository.findById(response.getSagaId()).orElse(null);
        if (state == null || state.getStatus() != SuspensionSagaStatus.AWAITING_NOTIFICATION) return;

        log.info("Pre-suspension notice sent for saga {}. Proceeding to physical cutoff.", state.getId());
        state.setStatus(SuspensionSagaStatus.NOTIFICATION_SENT);
        state.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(state);

        requestPhysicalCutoff(state);
    }

    private void requestPhysicalCutoff(SuspensionSagaState state) {
        state.setStatus(SuspensionSagaStatus.AWAITING_SUSPENSION);
        state.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(state);

        SuspensionCommand cmd = SuspensionCommand.builder()
                .commandId(UUID.randomUUID().toString())
                .sagaId(state.getId())
                .installationId(state.getInstallationId())
                .commandType("SUSPENSION_SUPPLY")
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendSuspensionCommand(cmd);
    }

    @Transactional
    public void handleSuspensionResponse(SuspensionResponse response) {
        SuspensionSagaState state = sagaRepository.findById(response.getSagaId()).orElse(null);
        if (state == null || state.getStatus() != SuspensionSagaStatus.AWAITING_SUSPENSION) return;

        if ("SUCCESS".equals(response.getStatus())) {
            state.setStatus(SuspensionSagaStatus.SUSPENSION_COMPLETED);
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            
            // Mark as complete. Another notification could be sent in real life confirming the cutoff.
            state.setStatus(SuspensionSagaStatus.COMPLETED);
            sagaRepository.save(state);
            log.info("Suspension saga {} fully COMPLETED.", state.getId());
            
        } else {
            state.setStatus(SuspensionSagaStatus.SUSPENSION_FAILED);
            state.setErrorMessage(response.getErrorMessage());
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            
            state.setStatus(SuspensionSagaStatus.FAILED);
            sagaRepository.save(state);
            log.info("Suspension saga {} FAILED.", state.getId());
        }
    }
}
