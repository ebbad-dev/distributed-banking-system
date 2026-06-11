package com.distributedbank.bank.dao;

import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.model.CurrentAccount;
import com.distributedbank.account.model.Customer;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.DatabaseManager;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.dao.TransactionDAO;
import com.distributedbank.transaction.model.IntraBankTransaction;
import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.bank.model.LedgerEntry;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LedgerEntryDAOTest {

    private LedgerEntryDAO ledgerEntryDAO;
    private TransactionDAO transactionDAO;
    private AccountDAO accountDAO;

    private Transaction testTransaction;

   @BeforeAll
void init() throws SQLException {
    // Create DAOs
    var customerDAO = new com.distributedbank.account.dao.CustomerDAO();
    accountDAO = new AccountDAO(customerDAO); 
    transactionDAO = new TransactionDAO(accountDAO);
    ledgerEntryDAO = new LedgerEntryDAO();

    // Enable foreign keys in SQLite
    try (Connection conn = DatabaseManager.getConnection()) {
        conn.createStatement().execute("PRAGMA foreign_keys = ON");
    }

    // Create a test customer
    Customer testCustomer = new Customer("Test User", "test@example.com", "TestPassword");
    customerDAO.save(testCustomer);


    // Create test accounts and assign the customer
    CurrentAccount source = new CurrentAccount(new Money(1000, "USD"), AccountState.ACTIVE, new Money(500, "USD"));
    CurrentAccount destination = new CurrentAccount(new Money(500, "USD"), AccountState.ACTIVE, new Money(200, "USD"));

    source.setCustomer(testCustomer);
    destination.setCustomer(testCustomer);

    // Save accounts with valid customer (branchId can still be null)
    accountDAO.save(source, null);
    accountDAO.save(destination, null);

    // Create test transaction
    testTransaction = new IntraBankTransaction(new Money(100, "USD"), source, destination);
    transactionDAO.save(testTransaction); // Save to satisfy foreign key
}

    @Test
    void testSaveAndFindById() {
        // Create LedgerEntry from transaction
        LedgerEntry entry = LedgerEntry.fromTransaction(testTransaction);
        ledgerEntryDAO.save(entry);

        LedgerEntry fetched = ledgerEntryDAO.findById(entry.getEntryId());
        assertNotNull(fetched, "LedgerEntry should be found");
        assertEquals(entry.getTransactionRefId(), fetched.getTransactionRefId());
        assertEquals(entry.getAmount(), fetched.getAmount());
    }

    @Test
    void testFindAll() {
        LedgerEntry entry1 = LedgerEntry.fromTransaction(testTransaction);
        ledgerEntryDAO.save(entry1);

        LedgerEntry entry2 = LedgerEntry.fromTransaction(testTransaction);
        ledgerEntryDAO.save(entry2);

        List<LedgerEntry> allEntries = ledgerEntryDAO.findAll();
        assertTrue(allEntries.size() >= 2, "At least 2 entries should exist");
    }

    @Test
    void testDeleteById() {
        LedgerEntry entry = LedgerEntry.fromTransaction(testTransaction);
        ledgerEntryDAO.save(entry);

        ledgerEntryDAO.deleteById(entry.getEntryId());
        LedgerEntry deleted = ledgerEntryDAO.findById(entry.getEntryId());
        assertNull(deleted, "LedgerEntry should be deleted");
    }

    @AfterAll
    void cleanup() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.createStatement().executeUpdate("DELETE FROM ledger_entries");
            conn.createStatement().executeUpdate("DELETE FROM transactions");
            conn.createStatement().executeUpdate("DELETE FROM accounts");
        }
    }
}
