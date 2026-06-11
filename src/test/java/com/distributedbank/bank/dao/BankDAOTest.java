package com.distributedbank.bank.dao;

import com.distributedbank.bank.model.Bank;
import com.distributedbank.bank.model.Branch;
import com.distributedbank.common.DatabaseManager;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BankDAOTest {

    private BankDAO bankDAO;

    @BeforeAll
    public void setupDatabase() throws Exception {
        // Use in-memory database for testing
        Connection conn = DatabaseManager.getConnection();
        Statement stmt = conn.createStatement();

        // Create tables
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS banks (
                id TEXT PRIMARY KEY,
                bank_identifier TEXT NOT NULL,
                name TEXT NOT NULL,
                created_at TIMESTAMP,
                updated_at TIMESTAMP
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS branches (
                id TEXT PRIMARY KEY,
                bank_id TEXT NOT NULL,
                branch_identifier TEXT NOT NULL,
                created_at TIMESTAMP,
                updated_at TIMESTAMP,
                FOREIGN KEY(bank_id) REFERENCES banks(id)
            )
        """);

        stmt.close();
        conn.close();

        bankDAO = new BankDAO();
    }

    @Test
    public void testSaveAndFindBankById() {
        Bank bank = new Bank("bank1", "B001", "Test Bank", LocalDateTime.now(), LocalDateTime.now());
        bankDAO.saveBank(bank);

        Optional<Bank> retrieved = bankDAO.findById(bank.getId());
        assertTrue(retrieved.isPresent());
        assertEquals("Test Bank", retrieved.get().getName());
        assertEquals("B001", retrieved.get().getBankId());
    }

    @Test
    public void testFindByBankIdentifier() {
        Bank bank = new Bank("bank2", "B002", "Second Bank", LocalDateTime.now(), LocalDateTime.now());
        bankDAO.saveBank(bank);

        Optional<Bank> retrieved = bankDAO.findByBankIdentifier("B002");
        assertTrue(retrieved.isPresent());
        assertEquals("Second Bank", retrieved.get().getName());
    }

    @Test
    public void testFindAllBanks() {
        Bank bankA = new Bank("bankA", "BA01", "Bank A", LocalDateTime.now(), LocalDateTime.now());
        Bank bankB = new Bank("bankB", "BB01", "Bank B", LocalDateTime.now(), LocalDateTime.now());
        bankDAO.saveBank(bankA);
        bankDAO.saveBank(bankB);

        List<Bank> banks = bankDAO.findAllBanks();
        assertTrue(banks.size() >= 2);
    }

    @Test
    public void testFindBranches() throws Exception {
        Bank bank = new Bank("bankX", "BX01", "Bank X", LocalDateTime.now(), LocalDateTime.now());
        bankDAO.saveBank(bank);

        Connection conn = DatabaseManager.getConnection();
        Statement stmt = conn.createStatement();

        // Insert branches
        stmt.executeUpdate("""
            INSERT INTO branches (id, bank_id, branch_identifier, created_at, updated_at)
            VALUES ('branch1', 'bankX', 'BR01', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        """);
        stmt.executeUpdate("""
            INSERT INTO branches (id, bank_id, branch_identifier, created_at, updated_at)
            VALUES ('branch2', 'bankX', 'BR02', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        """);
        stmt.close();
        conn.close();

        List<Branch> branches = bankDAO.findBranches("bankX");
        assertEquals(2, branches.size());
        assertEquals("BR01", branches.get(0).getBranchId());
        assertEquals("BR02", branches.get(1).getBranchId());
    }
}
