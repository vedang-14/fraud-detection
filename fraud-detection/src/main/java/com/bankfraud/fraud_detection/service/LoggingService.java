package com.bankfraud.fraud_detection.service;

import com.bankfraud.fraud_detection.model.TransactionLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class LoggingService {

    private static final String FILE_PATH = "logs.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Getter
    private List<TransactionLog> logs = new ArrayList<>();

    private String previousHash = "0";

    // ✅ Runs automatically when app starts
    @PostConstruct
    public void init() {
        initializeLogs();
    }

    // ✅ Load existing logs and set last hash
    private void initializeLogs() {
        List<TransactionLog> fileLogs = readLogsFromFile();

        if (!fileLogs.isEmpty()) {
            logs = new ArrayList<>(fileLogs);
            previousHash = logs.get(logs.size() - 1).getCurrentHash();
        }

        System.out.println("Logs initialized. Count: " + logs.size());
        System.out.println("Previous Hash set to: " + previousHash);
    }

    // ✅ Read logs from JSON file
    public List<TransactionLog> readLogsFromFile() {
        System.out.println("File path: " + new File(FILE_PATH).getAbsolutePath());

        try {
            return Arrays.asList(
                    objectMapper.readValue(new File(FILE_PATH), TransactionLog[].class)
            );
        } catch (Exception e) {
            System.out.println("Error reading logs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ✅ Add new log entry
    public void logTransaction(String data, int riskScore, String decision) {

        System.out.println(" logTransaction() called");
        String combined = data.trim() + "|" + riskScore + "|" + decision + "|" + previousHash;

        String currentHash = generateHash(combined);

        TransactionLog log = new TransactionLog(
                data,
                riskScore,
                decision,
                previousHash,
                currentHash
        );

        logs.add(log);
        previousHash = currentHash;

        saveLogsToFile();
    }

    // ✅ Save logs to JSON
    private void saveLogsToFile() {
        System.out.println(" Saving logs...");
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(FILE_PATH), logs);
        } catch (Exception e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
    }

    // ✅ SHA-256 Hash generator
    private String generateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException("Error generating hash");
        }
    }

    // ✅ Verify entire log chain
    public boolean verifyLogs() {
        System.out.println("Reading logs from file...");

        List<TransactionLog> logs = readLogsFromFile();

        if (logs.isEmpty()) return true;

        // 🔹 Verify first log
        TransactionLog first = logs.get(0);

        String recalculatedFirstHash = generateHash(
                first.getTransactionData().trim() + "|" +
                        first.getRiskScore() + "|" +
                        first.getDecision() + "|" +
                        first.getPreviousHash()
        );

        if (!first.getCurrentHash().equals(recalculatedFirstHash)) {
            System.out.println("Tampering detected at FIRST log!");
            return false;
        }

        // 🔹 Verify rest of chain
        for (int i = 1; i < logs.size(); i++) {
            TransactionLog current = logs.get(i);
            TransactionLog previous = logs.get(i - 1);

            String recalculatedHash = generateHash(
                    current.getTransactionData().trim() + "|" +
                            current.getRiskScore() + "|" +
                            current.getDecision() + "|" +
                            current.getPreviousHash()
            );

            System.out.println("Checking log " + i);
            System.out.println("Expected: " + recalculatedHash);
            System.out.println("Actual: " + current.getCurrentHash());

            if (!current.getCurrentHash().equals(recalculatedHash)) {
                System.out.println("Tampering detected at log index: " + i);
                return false;
            }

            if (!current.getPreviousHash().equals(previous.getCurrentHash())) {
                System.out.println("Hash chain broken at index: " + i);
                return false;
            }
        }

        return true;
    }
}