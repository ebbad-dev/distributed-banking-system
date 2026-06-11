package com.distributedbank.transaction.model;
import com.distributedbank.transaction.model.AccountTest;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntraBankTransactionTest {
    @Test
    void testCheck() {
        System.out.println("TEST IS RUNNING");
        assertTrue(true);
    }

    @Test
    void shouldExecuteIntraBankTransactionSuccessfully() throws Exception {

        // Arrange
        AccountTest sourceAccount = new AccountTest(
                "ACC-001",
                new Money(5000),
                AccountState.ACTIVE
        );

        AccountTest destinationAccount = new AccountTest(
                "ACC-002",
                new Money(2000),
                AccountState.ACTIVE
        );

        Money amount = new Money(1000);

        IntraBankTransaction transaction =
                new IntraBankTransaction(amount, sourceAccount, destinationAccount);


        transaction.execute();

        Assertions.assertEquals(new Money(4000), sourceAccount.getBalance());
        Assertions.assertEquals(new Money(3000), destinationAccount.getBalance());
        Assertions.assertEquals(TransactionState.COMPLETED, transaction.getState());
    }
}