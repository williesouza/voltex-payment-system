package com.voltex.collection.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InvoiceDTO {
    private String id;
    private String clientId;
    private String clientName;
    private String clientEmail;
    private String installationId;
    private BigDecimal totalAmount;
    private LocalDate dueDate;
    private String status;
}
