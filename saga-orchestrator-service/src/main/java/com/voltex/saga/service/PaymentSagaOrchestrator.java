package com.voltex.saga.service;

import com.voltex.events.fraud.FraudCheckCommand;
import com.voltex.events.fraud.FraudCheckResponse;
import com.voltex.events.invoice.PaymentInitiatedEvent;
import com.voltex.events.notification.NotificationCommand;
import com.voltex.events.notification.NotificationResponse;
import com.voltex.events.payment.PaymentCommand;
import com.voltex.events.payment.PaymentResponse;
import com.voltex.saga.domain.PaymentSagaState;
import com.voltex.saga.domain.PaymentSagaStatus;
import com.voltex.saga.kafka.SagaCommandProducer;
import com.voltex.saga.repository.PaymentSagaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Orchestrates the Payment Saga.
 * Happy Path: STARTED -> AWAITING_FRAUD_CHECK -> FRAUD_CHECK_PASSED -> AWAITING_PAYMENT -> PAYMENT_COMPLETED -> AWAITING_NOTIFICATION -> COMPLETED
 * Failure Paths: Trigger compensations and end up in CANCELLED / FAILED state.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentSagaOrchestrator {

    private final PaymentSagaRepository sagaRepository;
    private final SagaCommandProducer commandProducer;

    // 1. Start Saga
    @Transactional
    public void startPaymentSaga(PaymentInitiatedEvent event) {
        if (sagaRepository.existsById(event.getSagaId())) {
            log.warn("Payment saga {} already exists", event.getSagaId());
            return;
        }

        PaymentSagaState state = PaymentSagaState.builder()
                .id(event.getSagaId())
                .invoiceId(event.getInvoiceId())
                .clientId(event.getClientId())
                .installationId(event.getInstallationId())
                .amount(event.getAmount())
                .paymentMethod(event.getPaymentMethod())
                .status(PaymentSagaStatus.STARTED)
                .createdAt(LocalDateTime.now())
                .build();

        sagaRepository.save(state);
        log.info("Payment saga started: id={}", state.getId());

        // Next Step: Request Fraud Check
        requestFraudCheck(state);
    }

    // 2. Fraud Check Request
    private void requestFraudCheck(PaymentSagaState state) {
        state.setStatus(PaymentSagaStatus.AWAITING_FRAUD_CHECK);
        state.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(state);

        FraudCheckCommand command = FraudCheckCommand.builder()
                .commandId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .clientId(state.getClientId())
                .amount(state.getAmount())
                .paymentMethod(state.getPaymentMethod())
                .commandType("CHECK_FRAUD")
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendFraudCommand(command);
    }

    // 3. Handle Fraud Response
    @Transactional
    public void handleFraudResponse(FraudCheckResponse response) {
        PaymentSagaState state = sagaRepository.findById(response.getSagaId())
                .orElseThrow(() -> new RuntimeException("Saga not found: " + response.getSagaId()));

        if (state.getStatus() != PaymentSagaStatus.AWAITING_FRAUD_CHECK) {
            log.warn("Saga {} is not awaiting fraud check (current status: {})", state.getId(), state.getStatus());
            return; // Out of order or already processed
        }

        if ("CLEARED".equals(response.getStatus())) {
            state.setStatus(PaymentSagaStatus.FRAUD_CHECK_PASSED);
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            requestPayment(state);
        } else {
            state.setStatus(PaymentSagaStatus.FRAUD_CHECK_REJECTED);
            state.setErrorMessage(response.getRejectionReason());
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            
            // Refund invoice to OPEN via notification (we'll assume invoice service listens to saga updates in real life, or we send a direct command. For simplicity, we send a notification of failure to user)
            sendFailureNotification(state, response.getRejectionReason());
        }
    }

    // 4. Payment Request
    private void requestPayment(PaymentSagaState state) {
        state.setStatus(PaymentSagaStatus.AWAITING_PAYMENT);
        state.setUpdatedAt(LocalDateTime.now());
        sagaRepository.save(state);

        PaymentCommand command = PaymentCommand.builder()
                .commandId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .invoiceId(state.getInvoiceId())
                .clientId(state.getClientId())
                .amount(state.getAmount())
                .paymentMethod(state.getPaymentMethod())
                .commandType("EXECUTE")
                .idempotencyKey(state.getId())
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendPaymentCommand(command);
    }

    // 5. Handle Payment Response
    @Transactional
    public void handlePaymentResponse(PaymentResponse response) {
        PaymentSagaState state = sagaRepository.findById(response.getSagaId())
                .orElseThrow(() -> new RuntimeException("Saga not found: " + response.getSagaId()));

        if (state.getStatus() != PaymentSagaStatus.AWAITING_PAYMENT && state.getStatus() != PaymentSagaStatus.REVERTING_PAYMENT) {
            log.warn("Saga {} in invalid state for payment response: {}", state.getId(), state.getStatus());
            return;
        }

        if ("SUCCESS".equals(response.getStatus())) {
            if (state.getStatus() == PaymentSagaStatus.REVERTING_PAYMENT) {
                // It was a refund response
                state.setStatus(PaymentSagaStatus.CANCELLED);
                state.setUpdatedAt(LocalDateTime.now());
                sagaRepository.save(state);
            } else {
                state.setStatus(PaymentSagaStatus.PAYMENT_COMPLETED);
                state.setUpdatedAt(LocalDateTime.now());
                sagaRepository.save(state);
                sendSuccessNotification(state);
            }
        } else {
            // Payment Failed -> compensate Fraud (Release hold if any)
            state.setStatus(PaymentSagaStatus.PAYMENT_FAILED);
            state.setErrorMessage(response.getErrorMessage());
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);

            releaseFraudHold(state);
            sendFailureNotification(state, response.getErrorMessage());
        }
    }

    // 6. Handle Notification Response (Final Step)
    @Transactional
    public void handleNotificationResponse(NotificationResponse response) {
        PaymentSagaState state = sagaRepository.findById(response.getSagaId()).orElse(null);
        if (state == null) return;

        if (state.getStatus() == PaymentSagaStatus.AWAITING_NOTIFICATION) {
            state.setStatus(PaymentSagaStatus.COMPLETED);
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            log.info("Payment saga {} fully COMPLETED successfully.", state.getId());
            notifySagaFinished(state, com.voltex.events.saga.PaymentSagaCompletedEvent.SagaStatus.SUCCESS, null);
        } else if (state.getStatus() == PaymentSagaStatus.PAYMENT_FAILED || state.getStatus() == PaymentSagaStatus.FRAUD_CHECK_REJECTED) {
            state.setStatus(PaymentSagaStatus.FAILED);
            state.setUpdatedAt(LocalDateTime.now());
            sagaRepository.save(state);
            log.info("Payment saga {} FAILED and rolled back.", state.getId());
            notifySagaFinished(state, com.voltex.events.saga.PaymentSagaCompletedEvent.SagaStatus.FAILED, state.getErrorMessage());
        }
    }

    private void notifySagaFinished(PaymentSagaState state, com.voltex.events.saga.PaymentSagaCompletedEvent.SagaStatus status, String error) {
        com.voltex.events.saga.PaymentSagaCompletedEvent event = com.voltex.events.saga.PaymentSagaCompletedEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .invoiceId(state.getInvoiceId())
                .status(status)
                .errorMessage(error)
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.publishSagaCompleted(event);
    }

    // --- Compensações e Ações Auxiliares ---

    private void releaseFraudHold(PaymentSagaState state) {
        FraudCheckCommand cmd = FraudCheckCommand.builder()
                .commandId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .clientId(state.getClientId())
                .amount(state.getAmount())
                .paymentMethod(state.getPaymentMethod())
                .commandType("RELEASE_FRAUD_HOLD")
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendFraudCommand(cmd);
    }

    private void sendSuccessNotification(PaymentSagaState state) {
        state.setStatus(PaymentSagaStatus.AWAITING_NOTIFICATION);
        sagaRepository.save(state);

        NotificationCommand cmd = NotificationCommand.builder()
                .commandId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .clientId(state.getClientId())
                .templateType("PAYMENT_RECEIPT")
                .clientEmail("client@voltex.com") // mock
                .templateParams(Map.of(
                        "invoiceId", state.getInvoiceId(),
                        "amount", state.getAmount().toString(),
                        "method", state.getPaymentMethod()
                ))
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendNotificationCommand(cmd);
    }

    private void sendFailureNotification(PaymentSagaState state, String reason) {
        NotificationCommand cmd = NotificationCommand.builder()
                .commandId(java.util.UUID.randomUUID().toString())
                .sagaId(state.getId())
                .clientId(state.getClientId())
                .templateType("PAYMENT_FAILED_NOTICE")
                .clientEmail("client@voltex.com") // mock
                .templateParams(Map.of(
                        "invoiceId", state.getInvoiceId(),
                        "reason", reason != null ? reason : "Unknown error"
                ))
                .occurredAt(LocalDateTime.now())
                .build();
        commandProducer.sendNotificationCommand(cmd);
    }
}
