package com.bankfraud.fraud_detection.controller;

import com.bankfraud.fraud_detection.service.SandboxService;
import com.bankfraud.fraud_detection.service.FraudDetectionService;
import com.bankfraud.fraud_detection.service.LoggingService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final FraudDetectionService fraudService;
    private final SandboxService sandboxService;
    private final LoggingService loggingService;

    public TransactionController(FraudDetectionService fraudService,
                                 SandboxService sandboxService,
                                 LoggingService loggingService) {
        this.fraudService = fraudService;
        this.sandboxService = sandboxService;
        this.loggingService = loggingService;
    }

    @PostMapping ("/transaction")
    public String handleTransaction(@RequestBody Map<String, Object> transaction) {

        int riskScore = fraudService.calculateRiskScore(transaction);
        String decision = fraudService.getDecision(riskScore);

        String sandboxResult = "";

        if (riskScore > 80) {
            sandboxResult = sandboxService.executeInSandbox(riskScore);
        }
        else if (riskScore > 50) {
            sandboxResult = sandboxService.executeInSandbox(riskScore);
        }

        loggingService.logTransaction(transaction.toString(), riskScore, decision);

        System.out.println("Transaction: " + transaction);
        System.out.println("Risk Score: " + riskScore);
        System.out.println("Decision: " + decision);

        return "Risk Score: " + riskScore +
                " | Decision: " + decision +
                (sandboxResult.isEmpty() ? "" : " | " + sandboxResult);
    }

    @GetMapping("/logs")
    public Object getLogs() {
        return loggingService.getLogs();
    }
    @GetMapping("/verify-logs")
    public String verifyLogs() {

        System.out.println("VERIFY API CALLED");

        return loggingService.verifyLogs() ? "Logs are VALID ✅" : "Logs are TAMPERED ❌";
    }
}
