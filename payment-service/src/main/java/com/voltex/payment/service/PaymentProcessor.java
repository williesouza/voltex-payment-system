package com.voltex.payment.service;

import com.voltex.events.payment.PaymentCommand;
import com.voltex.events.payment.PaymentResponse;
import com.voltex.payment.domain.PaymentTransaction;
import com.voltex.payment.kafka.PaymentResponseProducer;
import com.voltex.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles the execution and compensation (refund) of payments.
 * Simulates integration with multiple external Payment Gateways (PIX, Boleto, Credit Card, Direct Debit).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessor {

    private final PaymentTransactionRepository transactionRepository;
    private final PaymentResponseProducer responseProducer;

    @Transactional
    public void processCommand(PaymentCommand command) {
        log.info("Processing PaymentCommand: sagaId={} action={} method={}", 
                command.getSagaId(), command.getCommandType(), command.getPaymentMethod());

        if ("EXECUTE".equals(command.getCommandType())) {
            executePayment(command);
        } else if ("REFUND".equals(command.getCommandType())) {
            refundPayment(command);
        } else {
            log.warn("Unknown payment action: {}", command.getCommandType());
        }
    }

    private void executePayment(PaymentCommand command) {
        // Idempotency check 
        Optional<PaymentTransaction> existing = transactionRepository.findBySagaId(command.getSagaId());
        if (existing.isPresent()) {
            PaymentTransaction tx = existing.get();
            log.warn("Payment already {} for sagaId={}", tx.getStatus(), command.getSagaId());
            publishResponse(command, tx.getStatus() == PaymentTransaction.TransactionStatus.SUCCESS ? "SUCCESS" : "FAILED", tx.getErrorMessage());
            return;
        }

        PaymentTransaction tx = PaymentTransaction.builder()
                .id(UUID.randomUUID().toString())
                .sagaId(command.getSagaId())
                .invoiceId(command.getInvoiceId())
                .clientId(command.getClientId())
                .amount(command.getAmount())
                .method(PaymentTransaction.PaymentMethod.valueOf(command.getPaymentMethod()))
                .status(PaymentTransaction.TransactionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        
        transactionRepository.save(tx);

        try {
            // Mock Gateway call
            String gatewayRef = mockGatewayCall(command);
            
            tx.setStatus(PaymentTransaction.TransactionStatus.SUCCESS);
            tx.setGatewayReferenceId(gatewayRef);
            tx.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(tx);
            
            publishResponse(command, "SUCCESS", null);
        } catch (Exception e) {
            tx.setStatus(PaymentTransaction.TransactionStatus.FAILED);
            tx.setErrorMessage(e.getMessage());
            tx.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(tx);
            
            publishResponse(command, "FAILED", e.getMessage());
        }
    }

    private void refundPayment(PaymentCommand command) {
        transactionRepository.findBySagaId(command.getSagaId()).ifPresent(tx -> {
            if (tx.getStatus() == PaymentTransaction.TransactionStatus.SUCCESS) {
                // Mock refund
                log.info("Refunding payment {} via gateway {}", tx.getId(), tx.getMethod());
                tx.setStatus(PaymentTransaction.TransactionStatus.REFUNDED);
                tx.setUpdatedAt(LocalDateTime.now());
                transactionRepository.save(tx);
                publishResponse(command, "SUCCESS", "Refunded successfully");
            }
        });
    }

    private String mockGatewayCall(PaymentCommand command) {
        // Simulating some business rules or failures for demonstration purposes
        if ("CREDIT_CARD".equals(command.getPaymentMethod())) {
            // Suppose amounts > 10000 on credit card are rejected by our mock gateway risk rules
            if (command.getAmount().doubleValue() > 10000.0) {
                throw new RuntimeException("Transaction declined by issuer: amount exceeds limit");
            }
        }
        
        // Simulating the physical processing time
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        
        return "GW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void publishResponse(PaymentCommand cmd, String status, String errorMsg) {
        PaymentResponse response = PaymentResponse.builder()
                .responseId(UUID.randomUUID().toString())
                .sagaId(cmd.getSagaId())
                .status(status)
                .errorMessage(errorMsg)
                .occurredAt(LocalDateTime.now())
                .build();
        responseProducer.publishResponse(response);
    }
}
