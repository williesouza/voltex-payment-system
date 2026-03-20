package com.voltex.invoice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InitiatePaymentRequest {

    @NotBlank(message = "paymentMethod is required")
    @Pattern(regexp = "PIX|BOLETO|CREDIT_CARD|DEBIT",
             message = "paymentMethod must be one of: PIX, BOLETO, CREDIT_CARD, DEBIT")
    private String paymentMethod;
}
