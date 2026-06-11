package com.distributedbank.bank.dao;

import com.distributedbank.bank.model.Bank;
import com.distributedbank.bank.model.Branch;
import com.distributedbank.common.DatabaseManager;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BranchDAOTest {

    private BranchDAO branchDAO;
    private BankDAO bankDAO;
    private String testBankId;

    @BeforeAll
    void init() throws SQLException {
        // Initialize DAOs
        branchDAO = new BranchDAO();
        bankDAO = new BankDAO();

        // Ensure a fresh database connection
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.createStatement().execute("PRAGMA foreign_keys = ON");
        }

        // Insert a test bank for branches
        Bank testBank = new Bank(
    java.util.UUID.randomUUID().toString(),  // id
    "TESTBANK001",                            // bankIdentifier
    "Test Bank",                              // name
    java.time.LocalDateTime.now(),            // createdAt
    java.time.LocalDateTime.now()             // updatedAt
);

        bankDAO.saveBank(testBank);
        testBankId = testBank.getId();
    }

    @Test
    void testSaveAndFindBranch() {
        // Create a branch
        Branch branch = new Branch("branch-001");
        
        // Save branch under test bank
        branchDAO.saveBranch(branch, testBankId);

        // Retrieve branch
        Optional<Branch> found = branchDAO.findById("branch-001");
        assertTrue(found.isPresent(), "Branch should be found after saving");
        assertEquals(branch.getBranchId(), found.get().getBranchId());
    }

    @Test
    void testFindNonExistentBranch() {
        // Should return empty optional
        Optional<Branch> found = branchDAO.findById("non-existent-branch");
        assertTrue(found.isEmpty(), "Non-existent branch should return empty Optional");
    }

    @AfterAll
    void cleanup() throws SQLException {
        // Clean up test data
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.createStatement().executeUpdate("DELETE FROM branches WHERE branch_identifier LIKE 'branch-%'");
            conn.createStatement().executeUpdate("DELETE FROM banks WHERE name = 'Test Bank'");
        }
    }
}
