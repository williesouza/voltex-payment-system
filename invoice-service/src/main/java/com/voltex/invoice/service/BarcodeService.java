package com.voltex.invoice.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates a mock boleto barcode number.
 * In production this would integrate with a bank API.
 */
@Component
public class BarcodeService {
    public String generate() {
        long code = ThreadLocalRandom.current().nextLong(10_000_000_000L, 99_999_999_999L);
        return "34191" + code + "10000" + code + "00000" + code + "1" + "0001000000000";
    }
}
