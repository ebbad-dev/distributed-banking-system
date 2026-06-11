package com.distributedbank.account.dao;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;

import java.math.BigDecimal;

public class AccountDAOTest {

    public static void main(String[] args) {
        System.out.println("=== TESTING ACCOUNT DAO ===\n");

        // Initialize DAOs
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO(customerDAO);

        // Test 1: Create and Save Customer
        System.out.println("--- Test 1: Create and Save Customer ---");
        Customer customer = new Customer("Alice Johnson", "alice@example.com", "password123");
        try {
            customerDAO.save(customer);
            System.out.println("✓ Customer saved with ID: " + customer.getId());
        } catch (Exception e) {
            System.out.println("✗ Failed to save customer: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        System.out.println();

        // Test 2: Create and Save Savings Account
        System.out.println("--- Test 2: Create and Save Savings Account ---");
        Money initialBalance = new Money(new BigDecimal("5000.00"), "USD");
        SavingsAccount savingsAccount = new SavingsAccount(initialBalance, AccountState.ACTIVE, 0.05);
        savingsAccount.setCustomer(customer);

        try {
            accountDAO.save(savingsAccount, null); // branchId can be null
            System.out.println("✓ Savings Account saved with ID: " + savingsAccount.getId());
            System.out.println("  Balance: " + savingsAccount.getBalance().getAmount());
            System.out.println("  Interest Rate: " + savingsAccount.getInterestRate());
        } catch (Exception e) {
            System.out.println("✗ Failed to save savings account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 3: Find Savings Account by ID
        System.out.println("--- Test 3: Find Savings Account by ID ---");
        try {
            Account foundAccount = accountDAO.findById(savingsAccount.getId());
            if (foundAccount != null) {
                System.out.println("✓ Account found!");
                System.out.println("  ID: " + foundAccount.getId());
                System.out.println("  Type: " + (foundAccount instanceof SavingsAccount ? "SAVINGS" : "CURRENT"));
                System.out.println("  Balance: " + foundAccount.getBalance().getAmount());
                System.out.println("  Customer: " + foundAccount.getCustomer().getFullName());
                System.out.println("  State: " + foundAccount.getState());

                if (foundAccount instanceof SavingsAccount) {
                    System.out.println("  Interest Rate: " + ((SavingsAccount) foundAccount).getInterestRate());
                }
            } else {
                System.out.println("✗ Account not found");
            }
        } catch (Exception e) {
            System.out.println("✗ Failed to find account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 4: Update Account (Deposit)
        System.out.println("--- Test 4: Update Account (Make Deposit) ---");
        try {
            Money depositAmount = new Money(new BigDecimal("1500.00"), "USD");
            savingsAccount.deposit(depositAmount);

            accountDAO.update(savingsAccount);
            System.out.println("✓ Account updated after deposit");
            System.out.println("  New Balance: " + savingsAccount.getBalance().getAmount());

            // Verify by fetching again
            Account verifyAccount = accountDAO.findById(savingsAccount.getId());
            System.out.println("  Verified Balance from DB: " + verifyAccount.getBalance().getAmount());
            System.out.println("  Match? " + (verifyAccount.getBalance().getAmount().compareTo(new BigDecimal("6500.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Failed to update account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 5: Update Account State (Freeze)
        System.out.println("--- Test 5: Freeze Account ---");
        try {
            savingsAccount.freeze();
            accountDAO.update(savingsAccount);

            Account frozenAccount = accountDAO.findById(savingsAccount.getId());
            System.out.println("✓ Account frozen");
            System.out.println("  State: " + frozenAccount.getState());
            System.out.println("  Is FROZEN? " + (frozenAccount.getState() == AccountState.FROZEN));
        } catch (Exception e) {
            System.out.println("✗ Failed to freeze account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 6: Create and Save Current Account
        System.out.println("--- Test 6: Create and Save Current Account ---");
        Money currentBalance = new Money(new BigDecimal("2000.00"), "USD");
        Money overdraftLimit = new Money(new BigDecimal("1000.00"), "USD");
        CurrentAccount currentAccount = new CurrentAccount(currentBalance, AccountState.ACTIVE, overdraftLimit);
        currentAccount.setCustomer(customer);

        try {
            accountDAO.save(currentAccount, null);
            System.out.println("✓ Current Account saved with ID: " + currentAccount.getId());
            System.out.println("  Balance: " + currentAccount.getBalance().getAmount());
            System.out.println("  Overdraft Limit: " + currentAccount.getOverdraftLimit().getAmount());
        } catch (Exception e) {
            System.out.println("✗ Failed to save current account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 7: Find Current Account by ID
        System.out.println("--- Test 7: Find Current Account by ID ---");
        try {
            Account foundCurrentAccount = accountDAO.findById(currentAccount.getId());
            if (foundCurrentAccount != null && foundCurrentAccount instanceof CurrentAccount) {
                CurrentAccount ca = (CurrentAccount) foundCurrentAccount;
                System.out.println("✓ Current Account found!");
                System.out.println("  ID: " + ca.getId());
                System.out.println("  Balance: " + ca.getBalance().getAmount());
                System.out.println("  Overdraft Limit: " + ca.getOverdraftLimit().getAmount());
                System.out.println("  Customer: " + ca.getCustomer().getFullName());
            } else {
                System.out.println("✗ Current Account not found or wrong type");
            }
        } catch (Exception e) {
            System.out.println("✗ Failed to find current account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 8: Test Overdraft Withdrawal
        System.out.println("--- Test 8: Test Overdraft Withdrawal ---");
        try {
            Money withdrawAmount = new Money(new BigDecimal("2500.00"), "USD");
            currentAccount.withdraw(withdrawAmount);

            accountDAO.update(currentAccount);
            System.out.println("✓ Withdrawal processed (using overdraft)");
            System.out.println("  New Balance: " + currentAccount.getBalance().getAmount());
            System.out.println("  Expected: -500.00");

            Account verifyAccount = accountDAO.findById(currentAccount.getId());
            System.out.println("  Verified Balance from DB: " + verifyAccount.getBalance().getAmount());
            System.out.println("  Match? " + (verifyAccount.getBalance().getAmount().compareTo(new BigDecimal("-500.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Failed overdraft test: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 9: Find Non-existent Account
        System.out.println("--- Test 9: Find Non-existent Account ---");
        try {
            Account notFound = accountDAO.findById("FAKE-ID-12345");
            if (notFound == null) {
                System.out.println("✓ Correctly returned null for non-existent account");
            } else {
                System.out.println("✗ Should have returned null");
            }
        } catch (Exception e) {
            System.out.println("✗ Exception thrown: " + e.getMessage());
        }
        System.out.println();

        System.out.println("=== ALL DAO TESTS COMPLETED ===");
    }
}