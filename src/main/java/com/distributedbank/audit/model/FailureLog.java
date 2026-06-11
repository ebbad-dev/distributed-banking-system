package com.distributedbank.audit.model;

public class FailureLog extends AuditLog {

    private final String failureType;
    private final String transactionId;

    public FailureLog(String message, String failureType, String transactionId) {
        super(message);
        this.failureType = failureType;
        this.transactionId = transactionId;
    }

    public String getFailureType() {
        return failureType;
    }

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public String toString() {
        return String.format("[Failure Log] %s | Type: %s | TxID: %s", getMessage(), failureType, transactionId);
    }
}
