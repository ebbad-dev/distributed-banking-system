package com.distributedbank.audit.model;

public class TransactionLog extends AuditLog {

    private final String transactionId;

    public TransactionLog(String message, String transactionId) {
        super(message);
        this.transactionId = transactionId;
    }

    public String getTransactionId() {
        return transactionId;
    }
    
    @Override
    public String toString() {
        return String.format("[Transaction Log] %s | TxID: %s", getMessage(), transactionId);
    }
}
