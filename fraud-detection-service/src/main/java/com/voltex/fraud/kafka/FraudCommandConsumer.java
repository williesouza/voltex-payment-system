package com.voltex.fraud.kafka;

import com.voltex.events.fraud.FraudCheckCommand;
import com.voltex.events.fraud.FraudCheckResponse;
import com.voltex.fraud.service.FraudRuleEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FraudCommandConsumer {

    private final FraudRuleEngine fraudRuleEngine;
    private final FraudResponseProducer responseProducer;

    @KafkaListener(topics = "${voltex.kafka.topics.fraud-commands}", groupId = "${spring.kafka.consumer.group-id}")
    public void onFraudCommand(FraudCheckCommand command) {
        log.info("Received FraudCheckCommand: sagaId={} type={}", command.getSagaId(), command.getCommandType());
        try {
            if ("CHECK_FRAUD".equals(command.getCommandType())) {
                FraudRuleEngine.FraudEvaluationResult result = fraudRuleEngine.evaluate(
                        command.getClientId(), command.getAmount(), command.getPaymentMethod());

                FraudCheckResponse response = FraudCheckResponse.builder()
                        .responseId(UUID.randomUUID().toString())
                        .sagaId(command.getSagaId())
                        .invoiceId(command.getInvoiceId())
                        .clientId(command.getClientId())
                        .status(result.status())
                        .riskScore(result.riskScore())
                        .rejectionReason(result.rejectionReason())
                        .occurredAt(LocalDateTime.now())
                        .build();

                responseProducer.publishResponse(response);
            } else if ("RELEASE_FRAUD_HOLD".equals(command.getCommandType())) {
                // In a real system, we'd release any reserved limit here.
                log.info("Releasing fraud hold for sagaId={}", command.getSagaId());
                FraudCheckResponse response = FraudCheckResponse.builder()
                        .responseId(UUID.randomUUID().toString())
                        .sagaId(command.getSagaId())
                        .invoiceId(command.getInvoiceId())
                        .clientId(command.getClientId())
                        .status("RELEASED")
                        .riskScore(0)
                        .occurredAt(LocalDateTime.now())
                        .build();
                responseProducer.publishResponse(response);
            } else {
                log.warn("Unknown commandType={}", command.getCommandType());
            }
        } catch (Exception e) {
            log.error("Failed to process fraud command for sagaId={}: {}", command.getSagaId(), e.getMessage(), e);
        }
    }
}
