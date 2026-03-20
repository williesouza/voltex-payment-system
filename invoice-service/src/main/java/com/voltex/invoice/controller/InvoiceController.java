package com.voltex.invoice.controller;

import com.voltex.invoice.domain.Invoice;
import com.voltex.invoice.dto.InitiatePaymentRequest;
import com.voltex.invoice.dto.InvoiceResponse;
import com.voltex.invoice.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(toResponse(invoiceService.getById(id)));
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponse>> getByClient(
            @RequestParam String clientId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(
                invoiceService.getByClient(clientId, status, period)
                        .stream().map(this::toResponse).collect(Collectors.toList()));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<Map<String, String>> initiatePayment(
            @PathVariable String id,
            @Valid @RequestBody InitiatePaymentRequest request) {
        String sagaId = invoiceService.initiatePayment(id, request.getPaymentMethod());
        return ResponseEntity.accepted().body(Map.of(
                "sagaId", sagaId,
                "invoiceId", id,
                "message", "Payment saga initiated. Track status via /api/sagas/" + sagaId
        ));
    }

    private InvoiceResponse toResponse(Invoice i) {
        return InvoiceResponse.builder()
                .id(i.getId())
                .installationId(i.getInstallationId())
                .clientId(i.getClientId())
                .period(i.getPeriod())
                .consumptionKwh(i.getConsumptionKwh())
                .baseAmount(i.getBaseAmount())
                .taxAmount(i.getTaxAmount())
                .totalAmount(i.getTotalAmount())
                .tariffBand(i.getTariffBand())
                .barcodeNumber(i.getBarcodeNumber())
                .dueDate(i.getDueDate())
                .status(i.getStatus().name())
                .currentSagaId(i.getCurrentSagaId())
                .createdAt(i.getCreatedAt())
                .paidAt(i.getPaidAt())
                .build();
    }
}
