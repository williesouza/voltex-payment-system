package com.voltex.notification.kafka;

import com.voltex.events.notification.NotificationCommand;
import com.voltex.events.notification.NotificationResponse;
import com.voltex.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationCommandConsumer {

    private final EmailService emailService;
    private final NotificationResponseProducer responseProducer;

    @KafkaListener(topics = "${voltex.kafka.topics.notification-commands}", groupId = "${spring.kafka.consumer.group-id}")
    public void onNotificationCommand(NotificationCommand command) {
        log.info("Received NotificationCommand: sagaId={} type={} to={}", 
                 command.getSagaId(), command.getTemplateType(), command.getClientEmail());
        
        try {
            String subject = "VOLTEX Energy - Notification";
            String body = "Dear " + command.getClientName() + ",\n\n";

            switch (command.getTemplateType()) {
                case "INVOICE_CREATED":
                    subject = "Your new invoice is ready";
                    body += "Your invoice " + command.getInvoiceId() + " in the amount of " + command.getAmount() + " was generated.\n";
                    body += "Due date: " + command.getDueDate();
                    break;
                case "PAYMENT_CONFIRMED":
                    subject = "Payment Receipt";
                    body += "We confirm the payment of your invoice " + command.getInvoiceId() + ".\n";
                    body += "Thank you!";
                    break;
                case "PAYMENT_REJECTED":
                    subject = "Payment Rejected";
                    body += "Your last payment attempt for invoice " + command.getInvoiceId() + " was rejected.\n";
                    body += "Please use another payment method.";
                    break;
                case "COLLECTION_D_MINUS_5":
                    subject = "Invoice Due Soon";
                    body += "Just a friendly reminder that your invoice " + command.getInvoiceId() + " is due on " + command.getDueDate() + ".\n";
                    break;
                case "COLLECTION_D30_SUSPENSION":
                    subject = "URGENT: Supply Suspension Notice";
                    body += "Your supply for installation has been SUSPENDED due to unpaid invoice " + command.getInvoiceId() + ".\n";
                    body += "Please pay the full amount of " + command.getAmount() + " to request theoretical restoration.";
                    break;
                default:
                    subject = "Message from VOLTEX Energy";
                    body += "You have a new standard notification regarding invoice " + command.getInvoiceId() + ".";
                    break;
            }

            // In production, we would skip if email is missing or malformed
            if (command.getClientEmail() != null && !command.getClientEmail().isEmpty()) {
                emailService.sendEmail(command.getClientEmail(), subject, body);
            } else {
                log.warn("No email provided for client {}", command.getClientId());
            }

            // Publish success response
            NotificationResponse response = NotificationResponse.builder()
                    .responseId(UUID.randomUUID().toString())
                    .sagaId(command.getSagaId())
                    .invoiceId(command.getInvoiceId())
                    .status("SUCCESS")
                    .occurredAt(LocalDateTime.now())
                    .build();
            responseProducer.publishResponse(response);

        } catch (Exception e) {
            log.error("Failed to process notification command: {}", e.getMessage(), e);
            NotificationResponse errorResponse = NotificationResponse.builder()
                    .responseId(UUID.randomUUID().toString())
                    .sagaId(command.getSagaId())
                    .invoiceId(command.getInvoiceId())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .occurredAt(LocalDateTime.now())
                    .build();
            responseProducer.publishResponse(errorResponse);
        }
    }
}
