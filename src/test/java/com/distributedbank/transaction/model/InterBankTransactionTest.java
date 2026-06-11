package com.distributedbank.transaction.model;
import com.distributedbank.transaction.model.AccountTest;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InterBankTransactionTest {

    @Test
    void testInvalidInterBankTransaction_InsufficientBalance() {
        AccountTest source = new AccountTest(
                "A1", new Money(100), AccountState.ACTIVE
        );
        AccountTest destination = new AccountTest(
                "B1", new Money(500), AccountState.ACTIVE
        );

        InterBankTransaction tx =
                new InterBankTransaction(
                        new Money(300), source, destination, "BANK-2"
                );

        assertThrows(IllegalStateException.class, tx::execute);
    }

    @Test
    void testRollbackRestoresBalanceOnFailure() {
        AccountTest source = new AccountTest(
                "A1", new Money(500), AccountState.ACTIVE
        );
        AccountTest destination = new AccountTest(
                "B1", new Money(200), AccountState.ACTIVE
        );

        InterBankTransaction tx =
                new InterBankTransaction(
                        new Money(300), source, destination, "BANK-2"
                );

        try {
            tx.execute();
        } catch (Exception ignored) {
        }

        if (tx.getState() == TransactionState.FAILED) {
            Assertions.assertEquals(
                    new Money(500),
                    source.getBalance(),
                    "Balance must be restored after rollback"
            );
        }
    }
}
