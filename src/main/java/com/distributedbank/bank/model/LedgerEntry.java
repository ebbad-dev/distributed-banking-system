package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.model.*;

import java.time.LocalDateTime;
public class LedgerEntry extends BaseEntity {
    private final String entryId;
    private final Money amount;
    private final LocalDateTime timestamp;
    private final String transactionRefId;
    private LedgerEntry(String entryId, Money amount, String transactionRefId) {// private constructor to prevent direct instantiation
        super();
        this.entryId = entryId;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.transactionRefId = transactionRefId;
    }
// Constructor for loading from DB (can remain public)
public LedgerEntry(String id, String entryId, Money amount, String transactionRefId, LocalDateTime createdAt, LocalDateTime updatedAt) {
    super(id, createdAt, updatedAt);
    this.entryId = entryId;
    this.amount = amount;
    this.timestamp = createdAt;
    this.transactionRefId = transactionRefId;
    }
public static LedgerEntry fromTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        return new LedgerEntry(
                java.util.UUID.randomUUID().toString(),            // entryId
                transaction.getAmount(),       // amount
                transaction.getId()            // transactionRefId points to transaction
        );
    }
public String getDetails(){// output ledger entry details
    return "LedgerEntry ID: " + entryId + ", Amount: " + amount + ", Timestamp: " + timestamp + ", Transaction Ref ID: " + transactionRefId;
}
public String getEntryId() {
        return entryId;
}
public Money getAmount() {
        return amount;
}
public LocalDateTime getTimestamp() {
        return timestamp;
}
public String getTransactionRefId() {
        return transactionRefId;
    }
}
