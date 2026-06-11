package com.distributedbank.bank.model;

import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BranchTest {

    @Test
    void testBranchCreation() {
        Branch branch = new Branch("BR001");
        assertEquals("BR001", branch.getBranchId());
        assertTrue(branch.getAllAccounts().isEmpty());
    }

    @Test
    void testAddAccount() {
        Branch branch = new Branch("BR001");
        SavingsAccount account = new SavingsAccount(new Money(100), AccountState.ACTIVE, 0.05);
        branch.addAccount(account);

        List<Account> accounts = branch.getAllAccounts();
        assertEquals(1, accounts.size());
        assertTrue(accounts.contains(account));
    }

    @Test
    void testGetAccountById() {
        Branch branch = new Branch("BR001");
        CurrentAccount account = new CurrentAccount(new Money(200), AccountState.ACTIVE, new Money(50));
        branch.addAccount(account);

        assertEquals(account, branch.getAccountById(account.getId()));
        assertNull(branch.getAccountById("non-existent-id"));
    }

    @Test
    void testGetAllAccountsUnmodifiable() {
        Branch branch = new Branch("BR001");
        SavingsAccount account = new SavingsAccount(new Money(100), AccountState.ACTIVE, 0.05);
        branch.addAccount(account);

        List<Account> accounts = branch.getAllAccounts();
        assertThrows(UnsupportedOperationException.class, () -> accounts.add(account));
    }

    @Test
    void testAddNullAccountThrowsException() {
        Branch branch = new Branch("BR001");
        assertThrows(IllegalArgumentException.class, () -> branch.addAccount(null));
    }
}
