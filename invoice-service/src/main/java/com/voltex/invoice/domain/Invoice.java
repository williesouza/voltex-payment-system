package com.voltex.invoice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "invoices",
        uniqueConstraints = @UniqueConstraint(columnNames = {"installation_id", "period"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "client_email", nullable = false)
    private String clientEmail;

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "period", nullable = false, length = 7)
    private String period;

    @Column(name = "consumption_kwh", nullable = false)
    private Double consumptionKwh;

    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "tariff_band", nullable = false, length = 10)
    private String tariffBand;

    @Column(name = "barcode_number", length = 54)
    private String barcodeNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InvoiceStatus status;

    @Column(name = "current_saga_id")
    private String currentSagaId;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    public enum InvoiceStatus {
        OPEN, OVERDUE, PAYMENT_PENDING, PAID, CANCELLED, SUSPENDED
    }
}
