package com.distributedbank.bank.model;

import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.model.IntraBankTransaction;
import com.distributedbank.transaction.model.TransactionState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LedgerTest {

    private Ledger ledger;
    private SavingsAccount sourceAccount;
    private CurrentAccount destinationAccount;

    @BeforeEach
    public void setUp() {
        ledger = new Ledger();

        // Create accounts
        sourceAccount = new SavingsAccount(new Money(1000), AccountState.ACTIVE, 0.05);
        destinationAccount = new CurrentAccount(new Money(500), AccountState.ACTIVE, new Money(200));

        // Set customers if needed
        sourceAccount.setCustomer(new Customer("Alice", "alice@example.com", "AlicePassword"));
        destinationAccount.setCustomer(new Customer("Bob", "bob@example.com", "BobPassword"));
    }

    @Test
    public void testLedgerInitiallyEmpty() {
        List<LedgerEntry> entries = ledger.getEntries();
        assertNotNull(entries);
        assertEquals(0, entries.size());
    }

    @Test
    public void testRecordEntryAddsLedgerEntry() throws Exception {
        // Create a transaction
        IntraBankTransaction tx = new IntraBankTransaction(new Money(200), sourceAccount, destinationAccount);
        tx.execute();  // completes transaction

        // Record in ledger
        ledger.recordEntry(tx);

        List<LedgerEntry> entries = ledger.getEntries();
        assertEquals(1, entries.size());

        LedgerEntry entry = entries.get(0);
        assertEquals(tx.getId(), entry.getEntryId());
        assertEquals(tx.getAmount(), entry.getAmount());
        assertEquals(tx.getId(), entry.getTransactionRefId());
        assertNotNull(entry.getTimestamp());

        System.out.println(entry.getDetails());
    }

    @Test
    public void testLedgerEntriesAreImmutable() throws Exception {
        IntraBankTransaction tx = new IntraBankTransaction(new Money(100), sourceAccount, destinationAccount);
        tx.execute();
        ledger.recordEntry(tx);

        List<LedgerEntry> entries = ledger.getEntries();
        assertThrows(UnsupportedOperationException.class, () -> 
            entries.add(LedgerEntry.fromTransaction(tx))
        );
    }

    @Test
    public void testMultipleEntries() throws Exception {
        IntraBankTransaction tx1 = new IntraBankTransaction(new Money(50), sourceAccount, destinationAccount);
        tx1.execute();
        ledger.recordEntry(tx1);

        IntraBankTransaction tx2 = new IntraBankTransaction(new Money(30), sourceAccount, destinationAccount);
        tx2.execute();
        ledger.recordEntry(tx2);

        List<LedgerEntry> entries = ledger.getEntries();
        assertEquals(2, entries.size());
    }

    @Test
    public void testRecordEntryWithNullTransaction() {
        assertThrows(IllegalArgumentException.class, () -> ledger.recordEntry(null));
    }
}
