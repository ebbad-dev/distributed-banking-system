package com.distributedbank.transaction.dao;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.common.DatabaseInitializer;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.model.IntraBankTransaction;
import com.distributedbank.transaction.model.InterBankTransaction;
import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import org.junit.jupiter.api.*;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionDAOTest {

    private TransactionDAO transactionDAO;
    private AccountDAO accountDAO;

    private Account source;
    private Account destination;

    @BeforeAll
    void setupDatabase() throws SQLException {

        DatabaseInitializer.initializeDatabase();

        accountDAO = new AccountDAO(new CustomerDAO());
        transactionDAO = new TransactionDAO(accountDAO);
    }

    @BeforeEach
    void setupAccounts() {
        // Simple test accounts using anonymous subclasses
        source = new Account(new Money(1000, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "SRC1"; }
            @Override public double calculateInterest() { return 0; }
        };
        destination = new Account(new Money(500, "USD"), AccountState.ACTIVE) {
            @Override public String getId() { return "DST1"; }
            @Override public double calculateInterest() { return 0; }
        };
    }

    @Test
    void testSaveAndFindIntraBankTransaction() throws SQLException {
        Transaction t = new IntraBankTransaction(new Money(200, "USD"), source, destination);

        transactionDAO.save(t);

        Transaction retrieved = transactionDAO.findById(t.getId());
        assertNotNull(retrieved);
        assertTrue(retrieved instanceof IntraBankTransaction);
        assertEquals(t.getAmount(), retrieved.getAmount());
        assertEquals(TransactionState.INITIATED, retrieved.getState());
        assertEquals(source.getId(), retrieved.getSourceAccount().getId());
        assertEquals(destination.getId(), retrieved.getDestinationAccount().getId());
    }

    @Test
    void testSaveAndFindInterBankTransaction() throws SQLException {
        InterBankTransaction t = new InterBankTransaction(new Money(300, "USD"), source, destination, "BANK-XYZ");

        transactionDAO.save(t);

        Transaction retrieved = transactionDAO.findById(t.getId());
        assertNotNull(retrieved);
        assertTrue(retrieved instanceof InterBankTransaction);

        InterBankTransaction inter = (InterBankTransaction) retrieved;
        assertEquals("BANK-XYZ", inter.getDestinationBankId());
        assertEquals(TransactionState.INITIATED, inter.getState());
        assertEquals(source.getId(), inter.getSourceAccount().getId());
        assertEquals(destination.getId(), inter.getDestinationAccount().getId());
    }

    @Test
    void testUpdateState() throws SQLException {
        Transaction t = new IntraBankTransaction(new Money(100, "USD"), source, destination);

        transactionDAO.save(t);

        // Change state to COMPLETED
        t.complete();
        transactionDAO.updateState(t);

        Transaction retrieved = transactionDAO.findById(t.getId());
        assertEquals(TransactionState.COMPLETED, retrieved.getState());
    }
}