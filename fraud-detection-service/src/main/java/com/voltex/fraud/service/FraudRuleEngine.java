package com.voltex.fraud.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class FraudRuleEngine {

    // Mock an in-memory storage for customer historical data
    private final Map<String, BigDecimal> customerAverageAmount = new ConcurrentHashMap<>();
    
    public FraudEvaluationResult evaluate(String clientId, BigDecimal amount, String paymentMethod) {
        log.info("Evaluating fraud risk for client={}, amount={}, method={}", clientId, amount, paymentMethod);
        
        int riskScore = 0;
        String rejectionReason = null;
        
        // Rule 1: High amount
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            riskScore += 50;
        }

        // Rule 2: Deviation from average
        BigDecimal avg = customerAverageAmount.getOrDefault(clientId, BigDecimal.ZERO);
        if (avg.compareTo(BigDecimal.ZERO) > 0 && amount.compareTo(avg.multiply(new BigDecimal("3"))) > 0) {
            riskScore += 30; // Amount > 3x average
        }
        
        // Update average (mock behavior)
        if (avg.equals(BigDecimal.ZERO)) {
            customerAverageAmount.put(clientId, amount);
        } else {
            // Simple moving average weight
            customerAverageAmount.put(clientId, avg.add(amount).divide(new BigDecimal("2")));
        }
        
        // Decide
        String status = "CLEARED";
        if (riskScore > 70) {
            status = "REJECTED";
            rejectionReason = "High risk score based on amount and historical deviation";
            log.warn("Payment rejected for client={}. Score={}", clientId, riskScore);
        } else {
            log.info("Payment cleared for client={}. Score={}", clientId, riskScore);
        }
        
        return new FraudEvaluationResult(status, riskScore, rejectionReason);
    }
    
    public record FraudEvaluationResult(String status, int riskScore, String rejectionReason) {}
}
