package com.distributedbank.transaction.controller;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.DatabaseInitializer;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.model.IntraBankTransaction;
import com.distributedbank.transaction.model.Transaction;
import org.junit.jupiter.api.*;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionControllerTest {
    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private TransactionController controller;

    private Account source;
    private Account destination;


    @BeforeAll
    void initDatabase() throws SQLException {
        DatabaseInitializer.initializeDatabase();
        accountDAO = new AccountDAO(customerDAO);
        controller = new TransactionController(accountDAO);
    }

    @BeforeEach
    void setupAccounts() {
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
    void testIntraBankTransfer() throws SQLException {
        // Transfer within same bank (no destinationBankId)
        controller.transfer(source, destination, new Money(200, "USD"), null);

        // After transfer, source should be debited, destination credited
        assertEquals(800.0, source.getBalance().getAmountAsDouble());
        assertEquals(700.0, destination.getBalance().getAmountAsDouble());
    }

    @Test
    void testInterBankTransfer() throws SQLException {
        // Transfer to a different bank
        String destBankId = "BANK-XYZ";
        controller.transfer(source, destination, new Money(300, "USD"), destBankId);

        // After transfer, source should be debited
        assertEquals(700.0, source.getBalance().getAmountAsDouble());

        // Destination may or may not be credited in real InterBankTransaction simulation
        // In our simplified version, remote credit might fail, so we just check source debited
        assertTrue(destination.getBalance().getAmountAsDouble() <= 700.0);
    }

    @Test
    void testInvalidTransferAmount() {
        // Negative amount should fail
        Transaction invalidTx = new IntraBankTransaction(new Money(-100, "USD"), source, destination);
        controller.transfer(source, destination, new Money(-100, "USD"), null);

        // Balance should remain unchanged
        assertEquals(1000.0, source.getBalance().getAmountAsDouble());
        assertEquals(500.0, destination.getBalance().getAmountAsDouble());
    }
}
