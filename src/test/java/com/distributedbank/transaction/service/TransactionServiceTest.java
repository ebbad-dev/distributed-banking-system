package com.distributedbank.transaction.service;

import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import com.distributedbank.common.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// ✅ Top-level test class
public class TransactionServiceTest {

    private TransactionService service;
    private Account source;
    private Account destination;
    private TestTransaction tx;

    static class TestTransaction extends Transaction {
        public TestTransaction(Money amount, Account source, Account destination) {
            super(amount, source, destination);
        }

        @Override
        public void execute() {
        }

        public void markSourceDebited() { this.sourceDebited = true; }
        public void markDestinationCredited() { this.destinationCredited = true; }
    }

    @BeforeEach
    void setup() {
        AccountDAO accountDAO = new AccountDAO(null); // DAO not needed for this test
        service = new TransactionService(accountDAO);

        source = new Account(new Money(1000, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "SRC1"; }
            @Override public double calculateInterest() { return 0; }
        };

        destination = new Account(new Money(500, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "DST1"; }
            @Override public double calculateInterest() { return 0; }
        };

        tx = new TestTransaction(new Money(200, "USD"), source, destination);
    }

    @Test
    void testInitiateTransactionValidationFail() {
        TestTransaction invalidTx = new TestTransaction(new Money(-50, "USD"), source, destination);
        service.initiateTransaction(invalidTx);
        assertEquals(TransactionState.FAILED, invalidTx.getState());
    }

    @Test
    void testInitiateTransactionSuccess() {
        service.initiateTransaction(tx);
        assertEquals(TransactionState.INITIATED, tx.getState());
    }

    @Test
    void testRollbackTransaction() {
        // ✅ Mark the transaction as having debited/credited accounts
        tx.markSourceDebited();
        tx.markDestinationCredited();

        Money sourceBefore = source.getBalance();
        Money destinationBefore = destination.getBalance();

        service.rollbackTransaction(tx);

        assertEquals(TransactionState.ROLLED_BACK, tx.getState());
        assertEquals(sourceBefore.add(tx.getAmount()), source.getBalance());
        assertEquals(destinationBefore.subtract(tx.getAmount()), destination.getBalance());
    }
}
