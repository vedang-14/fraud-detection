package com.bankfraud.fraud_detection.model;

import lombok.Getter;

@Getter
public class TransactionLog {

    private  String transactionData;
    private  int riskScore;
    private String decision;
    private  String previousHash;
    private  String currentHash;

    public TransactionLog() {
    }

    public TransactionLog(String transactionData, int riskScore, String decision,
                          String previousHash, String currentHash) {
        this.transactionData = transactionData;
        this.riskScore = riskScore;
        this.decision = decision;
        this.previousHash = previousHash;
        this.currentHash = currentHash;

    }


}

