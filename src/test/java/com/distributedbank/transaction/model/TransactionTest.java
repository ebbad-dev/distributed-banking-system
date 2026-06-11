package com.distributedbank.transaction.model;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    static class TestTransaction extends Transaction {

        public TestTransaction(Money amount, Account source, Account destination) {
            super(amount, source, destination);
        }

        @Override
        public void execute() {
        }

    }

    Account source;
    Account destination;
    Money amount;
    TestTransaction tx;

    @BeforeEach
    void setup() {
        // Stub accounts using anonymous subclasses
        source = new Account(new Money(1000, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "SRC1"; }
            @Override public double calculateInterest() { return 0; }
        };

        destination = new Account(new Money(500, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "DST1"; }
            @Override public double calculateInterest() { return 0; }
        };

        amount = new Money(200, "USD");
        tx = new TestTransaction(amount, source, destination);
    }

    @Test
    void testIsValidInitially() {
        assertTrue(tx.isValid(), "New transaction should be valid");
    }

    @Test
    void testCompleteSetsStateToCompleted() {
        tx.complete();
        assertEquals(TransactionState.COMPLETED, tx.getState());
    }

    @Test
    void testFailSetsStateToFailed() {
        tx.fail("Some failure reason");
        assertEquals(TransactionState.FAILED, tx.getState());
    }

    @Test
    void testRollbackWhenNoDebitsCredits() {
        // Initially, sourceDebited and destinationCredited are false
        tx.rollback();
        assertEquals(TransactionState.ROLLED_BACK, tx.getState(),
                "Rollback should succeed if no debits or credits");
    }

    @Test
    void testRollbackWithSourceDebited() {
        tx.sourceDebited = true;
        Money sourceBalanceBefore = source.getBalance();

        tx.rollback();

        assertEquals(TransactionState.ROLLED_BACK, tx.getState());
        assertEquals(sourceBalanceBefore.add(amount), source.getBalance(),
                "Source account should be refunded during rollback");
    }

    @Test
    void testRollbackWithDestinationCredited() {
        tx.destinationCredited = true;
        Money destinationBalanceBefore = destination.getBalance();

        tx.rollback();

        assertEquals(TransactionState.ROLLED_BACK, tx.getState());
        assertEquals(destinationBalanceBefore.subtract(amount), destination.getBalance(),
                "Destination account should be debited during rollback");
    }

    @Test
    void testRollbackWithBothDebitedAndCredited() {
        tx.sourceDebited = true;
        tx.destinationCredited = true;
        Money sourceBalanceBefore = source.getBalance();
        Money destinationBalanceBefore = destination.getBalance();

        tx.rollback();

        assertEquals(TransactionState.ROLLED_BACK, tx.getState());
        assertEquals(sourceBalanceBefore.add(amount), source.getBalance());
        assertEquals(destinationBalanceBefore.subtract(amount), destination.getBalance());
    }
}