package com.distributedbank.account.service;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.account.service.AccountService;
import com.distributedbank.audit.service.AuditService;
import com.distributedbank.common.Money;

import java.math.BigDecimal;

public class AccountServiceTest {

    public static void main(String[] args) {
        System.out.println("=== TESTING ACCOUNT SERVICE ===\n");

        // Initialize dependencies
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO(customerDAO);
        AuditService auditService = new AuditService(); // Assuming you have this
        AccountService accountService = new AccountService(accountDAO, customerDAO, auditService);

        // Test 1: Open Savings Account
        System.out.println("--- Test 1: Open Savings Account ---");
        try {
            Customer customer1 = new Customer("Bob Smith", "bob@example.com", "password456");
            Account savingsAccount = accountService.openAccount("SAVINGS", customer1);

            System.out.println("✓ Savings Account opened!");
            System.out.println("  Account ID: " + savingsAccount.getId());
            System.out.println("  Customer: " + savingsAccount.getCustomer().getFullName());
            System.out.println("  Balance: " + savingsAccount.getBalance().getAmount());
            System.out.println("  State: " + savingsAccount.getState());
            System.out.println("  Type: " + (savingsAccount instanceof SavingsAccount ? "SAVINGS" : "OTHER"));
        } catch (Exception e) {
            System.out.println("✗ Failed to open savings account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 2: Open Current Account
        System.out.println("--- Test 2: Open Current Account ---");
        try {
            Customer customer2 = new Customer("Carol White", "carol@example.com", "password789");
            Account currentAccount = accountService.openAccount("CURRENT", customer2);

            System.out.println("✓ Current Account opened!");
            System.out.println("  Account ID: " + currentAccount.getId());
            System.out.println("  Customer: " + currentAccount.getCustomer().getFullName());
            System.out.println("  Balance: " + currentAccount.getBalance().getAmount());
            System.out.println("  Type: " + (currentAccount instanceof CurrentAccount ? "CURRENT" : "OTHER"));

            if (currentAccount instanceof CurrentAccount) {
                CurrentAccount ca = (CurrentAccount) currentAccount;
                System.out.println("  Overdraft Limit: " + ca.getOverdraftLimit().getAmount());
            }
        } catch (Exception e) {
            System.out.println("✗ Failed to open current account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 3: Deposit Money via Service
        System.out.println("--- Test 3: Deposit Money via Service ---");
        try {
            Customer customer3 = new Customer("Dave Brown", "dave@example.com", "password999");
            Account account = accountService.openAccount("SAVINGS", customer3);
            String accountId = account.getId();

            System.out.println("Account created with balance: " + account.getBalance().getAmount());

            Money depositAmount = new Money(new BigDecimal("2500.00"), "USD");
            accountService.deposit(accountId, depositAmount);

            Account updatedAccount = accountService.getAccount(accountId);
            System.out.println("✓ Deposit successful!");
            System.out.println("  New Balance: " + updatedAccount.getBalance().getAmount());
            System.out.println("  Expected: 2500.00");
            System.out.println("  Match? " + (updatedAccount.getBalance().getAmount().compareTo(new BigDecimal("2500.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Failed to deposit: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 4: Withdraw Money via Service
        System.out.println("--- Test 4: Withdraw Money via Service ---");
        try {
            Customer customer4 = new Customer("Eve Green", "eve@example.com", "password111");
            Account account = accountService.openAccount("SAVINGS", customer4);
            String accountId = account.getId();

            // First deposit some money
            Money depositAmount = new Money(new BigDecimal("5000.00"), "USD");
            accountService.deposit(accountId, depositAmount);

            System.out.println("Balance after deposit: " + accountService.getAccount(accountId).getBalance().getAmount());

            // Now withdraw
            Money withdrawAmount = new Money(new BigDecimal("1500.00"), "USD");
            accountService.withdraw(accountId, withdrawAmount);

            Account updatedAccount = accountService.getAccount(accountId);
            System.out.println("✓ Withdrawal successful!");
            System.out.println("  New Balance: " + updatedAccount.getBalance().getAmount());
            System.out.println("  Expected: 3500.00");
            System.out.println("  Match? " + (updatedAccount.getBalance().getAmount().compareTo(new BigDecimal("3500.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Failed to withdraw: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 5: Close Account via Service
        System.out.println("--- Test 5: Close Account via Service ---");
        try {
            Customer customer5 = new Customer("Frank Black", "frank@example.com", "password222");
            Account account = accountService.openAccount("SAVINGS", customer5);
            String accountId = account.getId();

            System.out.println("Account state before closing: " + account.getState());

            accountService.closeAccount(accountId);

            Account closedAccount = accountService.getAccount(accountId);
            System.out.println("✓ Account closed!");
            System.out.println("  New State: " + closedAccount.getState());
            System.out.println("  Is CLOSED? " + (closedAccount.getState() == AccountState.CLOSED));
        } catch (Exception e) {
            System.out.println("✗ Failed to close account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 6: Get Account by ID
        System.out.println("--- Test 6: Get Account by ID ---");
        try {
            Customer customer6 = new Customer("Grace Yellow", "grace@example.com", "password333");
            Account account = accountService.openAccount("CURRENT", customer6);
            String accountId = account.getId();

            Account retrievedAccount = accountService.getAccount(accountId);
            System.out.println("✓ Account retrieved!");
            System.out.println("  ID matches? " + accountId.equals(retrievedAccount.getId()));
            System.out.println("  Customer: " + retrievedAccount.getCustomer().getFullName());
            System.out.println("  Balance: " + retrievedAccount.getBalance().getAmount());
        } catch (Exception e) {
            System.out.println("✗ Failed to get account: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        // Test 7: Try to deposit to non-existent account (should fail)
        System.out.println("--- Test 7: Deposit to Non-existent Account (Should Fail) ---");
        try {
            Money amount = new Money(new BigDecimal("100.00"), "USD");
            accountService.deposit("FAKE-ID-12345", amount);
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();

        // Test 8: Try to withdraw more than balance (should fail)
        System.out.println("--- Test 8: Withdraw More Than Balance (Should Fail) ---");
        try {
            Customer customer8 = new Customer("Henry Red", "henry@example.com", "password444");
            Account account = accountService.openAccount("SAVINGS", customer8);
            String accountId = account.getId();

            // Deposit 100
            accountService.deposit(accountId, new Money(new BigDecimal("100.00"), "USD"));

            // Try to withdraw 500
            accountService.withdraw(accountId, new Money(new BigDecimal("500.00"), "USD"));
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented withdrawal: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();

        // Test 9: Open account with invalid type (should fail)
        System.out.println("--- Test 9: Open Account with Invalid Type (Should Fail) ---");
        try {
            Customer customer9 = new Customer("Ivy Blue", "ivy@example.com", "password555");
            accountService.openAccount("INVALID_TYPE", customer9);
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();

        // Test 10: Multiple Operations on Same Account
        System.out.println("--- Test 10: Multiple Operations on Same Account ---");
        try {
            Customer customer10 = new Customer("Jack Purple", "jack@example.com", "password666");
            Account account = accountService.openAccount("CURRENT", customer10);
            String accountId = account.getId();

            System.out.println("Initial balance: " + accountService.getAccount(accountId).getBalance().getAmount());

            accountService.deposit(accountId, new Money(new BigDecimal("1000.00"), "USD"));
            System.out.println("After deposit 1000: " + accountService.getAccount(accountId).getBalance().getAmount());

            accountService.withdraw(accountId, new Money(new BigDecimal("300.00"), "USD"));
            System.out.println("After withdraw 300: " + accountService.getAccount(accountId).getBalance().getAmount());

            accountService.deposit(accountId, new Money(new BigDecimal("500.00"), "USD"));
            System.out.println("After deposit 500: " + accountService.getAccount(accountId).getBalance().getAmount());

            Account finalAccount = accountService.getAccount(accountId);
            System.out.println("✓ Multiple operations completed!");
            System.out.println("  Final Balance: " + finalAccount.getBalance().getAmount());
            System.out.println("  Expected: 1200.00");
            System.out.println("  Match? " + (finalAccount.getBalance().getAmount().compareTo(new BigDecimal("1200.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Failed multiple operations: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();

        System.out.println("=== ALL SERVICE TESTS COMPLETED ===");
    }
}