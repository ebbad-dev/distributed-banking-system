package com.distributedbank.transaction.model;

public enum TransactionState {
    INITIATED,
    PENDING,
    COMPLETED,
    FAILED,
    ROLLED_BACK
}
