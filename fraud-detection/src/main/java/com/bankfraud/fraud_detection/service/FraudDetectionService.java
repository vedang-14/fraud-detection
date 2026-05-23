package com.bankfraud.fraud_detection.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FraudDetectionService {

    public int calculateRiskScore(Map<String, Object> transaction) {

        int riskScore = 0;

        // Rule 1: High amount
        int amount = (int) transaction.get("amount");
        if (amount > 50000) {
            riskScore += 50;
        }

        // Rule 2: Night transaction
        String time = (String) transaction.getOrDefault("time", "12:00");
        int hour = Integer.parseInt(time.split(":")[0]);
        if (hour > 22 || hour < 5) {
            riskScore += 20;
        }

        // Rule 3: Location mismatch (assume Pune is normal)
        String location = (String) transaction.getOrDefault("location", "Unknown");
        if (!location.equalsIgnoreCase("Pune")) {
            riskScore += 30;
        }

        return riskScore;
    }

    public String getDecision(int riskScore) {

        if (riskScore >= 70) {
            return "BLOCKED ❌";
        }
        else if (riskScore >= 40) {
            return "SUSPICIOUS ⚠️";
        }
        else {
            return "APPROVED ✅";
        }
    }
}