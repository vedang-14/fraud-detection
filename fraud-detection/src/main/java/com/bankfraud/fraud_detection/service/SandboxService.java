package com.bankfraud.fraud_detection.service;

import org.springframework.stereotype.Service;

@Service
public class SandboxService {

    public String executeInSandbox(int riskScore) {

        if (riskScore > 80) {
            return "SANDBOX RESULT: Malicious behavior detected 🚨";
        }
        else if (riskScore > 50) {
            return "SANDBOX RESULT: Suspicious activity ⚠️";
        }
        else {
            return "SANDBOX RESULT: Safe ✅";
        }
    }
}