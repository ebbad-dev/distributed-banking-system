package com.distributedbank.bank.model;

import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    private Bank bank;
    private Branch branch;
    private Account savingsAccount;
    private Account currentAccount;

    @BeforeEach
    void setUp() {
        bank = new Bank("BANK-001", "Test Bank");
        branch = new Branch("BR-001");
        bank.createBranch(branch);

        savingsAccount = new SavingsAccount(new Money(1000), AccountState.ACTIVE, 0.05);
        currentAccount = new CurrentAccount(new Money(500), AccountState.ACTIVE, new Money(200));

        branch.addAccount(savingsAccount);
        branch.addAccount(currentAccount);
    }

    @Test
    void testCreateBranch() {
        Branch newBranch = new Branch("BR-002");
        bank.createBranch(newBranch);

        assertEquals(newBranch, bank.getBranchById("BR-002"));
    }

    @Test
    void testGetBranchByIdReturnsNullIfNotFound() {
        assertNull(bank.getBranchById("NON_EXISTENT"));
    }

    @Test
    void testInitiateTransactionSuccess() {
        // Minimal stub transaction for testing
        Transaction tx = new Transaction(new Money(100), savingsAccount, currentAccount) {
            @Override
            public void execute() {
                // Just move money without audit/logging
                savingsAccount.withdraw(getAmount());
                currentAccount.deposit(getAmount());
                setState(TransactionState.COMPLETED);
            }
        };

        LocalDateTime beforeUpdate = bank.getUpdatedAt();
        bank.initiateTransaction(tx);
        LocalDateTime afterUpdate = bank.getUpdatedAt();

        assertEquals(TransactionState.COMPLETED, tx.getState());
        assertEquals(new Money(900), savingsAccount.getBalance());
        assertEquals(new Money(600), currentAccount.getBalance());
        assertTrue(afterUpdate.isAfter(beforeUpdate) || afterUpdate.isEqual(beforeUpdate));
    }

    @Test
    void testInitiateTransactionWithNullTransactionThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> bank.initiateTransaction(null));
        assertEquals("Transaction cannot be null", exception.getMessage());
    }

    @Test
    void testCreateBranchWithNullThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> bank.createBranch(null));
        assertEquals("Branch cannot be null", exception.getMessage());
    }
}
