package com.distributedbank.account.model;
import com.distributedbank.account.model.CurrentAccount;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.account.model.Customer;
import com.distributedbank.common.Money;
import java.time.LocalDateTime;

public class CurrentAccountTest {

    public static void main(String[] args) {
        System.out.println("=== CurrentAccount Model Tests ===\n");

        testCurrentAccountCreation();
        testGetOverdraftLimit();
        testSetOverdraftLimit();
        testCalculateInterest();
        testDeposit();
        testDepositToClosedAccount();
        testDepositNegativeAmount();
        testDepositZeroAmount();
        testWithdraw();
        testWithdrawWithOverdraft();
        testWithdrawExceedingOverdraftLimit();
        testWithdrawFromFrozenAccount();
        testSetCustomer();
        testSetBalance();
        testSetState();
        testSetId();
        testClose();
        testFreeze();
        testTouchOnOverdraftLimitChange();
        testTouchOnWithdraw();
        testTouchOnDeposit();

        System.out.println("\n=== All CurrentAccount Tests Completed ===");
    }

    private static void testCurrentAccountCreation() {
        System.out.println("TEST: CurrentAccount Creation");
        Money balance = new Money(1000.0);
        Money overdraftLimit = new Money(500.0);
        CurrentAccount account = new CurrentAccount(balance, AccountState.ACTIVE, overdraftLimit);

        System.out.println("  Balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  State: " + account.getState());
        System.out.println("  Overdraft Limit: " + account.getOverdraftLimit().getAmountAsDouble());
        System.out.println("  ID: " + account.getId());
        System.out.println("  PASS: CurrentAccount created successfully\n");
    }

    private static void testGetOverdraftLimit() {
        System.out.println("TEST: Get Overdraft Limit");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        Money limit = account.getOverdraftLimit();
        System.out.println("  Overdraft Limit: " + limit.getAmountAsDouble());
        if (limit.getAmountAsDouble() == 500.0) {
            System.out.println("  PASS: Overdraft limit retrieved correctly\n");
        } else {
            System.out.println("  FAIL: Overdraft limit incorrect\n");
        }
    }

    private static void testSetOverdraftLimit() {
        System.out.println("TEST: Set Overdraft Limit");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        account.setOverdraftLimit(new Money(1000.0));
        System.out.println("  New Overdraft Limit: " + account.getOverdraftLimit().getAmountAsDouble());
        if (account.getOverdraftLimit().getAmountAsDouble() == 1000.0) {
            System.out.println("  PASS: Overdraft limit updated successfully\n");
        } else {
            System.out.println("  FAIL: Overdraft limit not updated correctly\n");
        }
    }

    private static void testCalculateInterest() {
        System.out.println("TEST: Calculate Interest");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        double interest = account.calculateInterest();
        System.out.println("  Calculated Interest: " + interest);
        if (interest == 0.0) {
            System.out.println("  PASS: Current accounts have no interest (0.0)\n");
        } else {
            System.out.println("  FAIL: Interest should be 0.0 for current accounts\n");
        }
    }

    private static void testDeposit() {
        System.out.println("TEST: Deposit");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Initial Balance: " + account.getBalance().getAmountAsDouble());
        account.deposit(new Money(500.0));
        System.out.println("  Balance after deposit: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 1500.0) {
            System.out.println("  PASS: Deposit successful\n");
        } else {
            System.out.println("  FAIL: Deposit failed\n");
        }
    }

    private static void testDepositToClosedAccount() {
        System.out.println("TEST: Deposit to Closed Account");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.CLOSED, new Money(500.0));

        try {
            account.deposit(new Money(500.0));
            System.out.println("  FAIL: Should throw exception for closed account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented deposit to closed account\n");
        }
    }

    private static void testDepositNegativeAmount() {
        System.out.println("TEST: Deposit Negative Amount");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        try {
            account.deposit(new Money(-500.0));
            System.out.println("  FAIL: Should throw exception for negative amount\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented negative deposit\n");
        }
    }

    private static void testDepositZeroAmount() {
        System.out.println("TEST: Deposit Zero Amount");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        try {
            account.deposit(new Money(0.0));
            System.out.println("  FAIL: Should throw exception for zero amount\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented zero deposit\n");
        }
    }

    private static void testWithdraw() {
        System.out.println("TEST: Withdraw");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Initial Balance: " + account.getBalance().getAmountAsDouble());
        account.withdraw(new Money(300.0));
        System.out.println("  Balance after withdrawal: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 700.0) {
            System.out.println("  PASS: Withdrawal successful\n");
        } else {
            System.out.println("  FAIL: Withdrawal failed\n");
        }
    }

    private static void testWithdrawWithOverdraft() {
        System.out.println("TEST: Withdraw with Overdraft");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Initial Balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  Overdraft Limit: " + account.getOverdraftLimit().getAmountAsDouble());
        System.out.println("  Available: 1000 + 500 = 1500");

        account.withdraw(new Money(1200.0));
        System.out.println("  Balance after withdrawal of 1200: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == -200.0) {
            System.out.println("  PASS: Overdraft withdrawal successful\n");
        } else {
            System.out.println("  FAIL: Overdraft withdrawal failed\n");
        }
    }

    private static void testWithdrawExceedingOverdraftLimit() {
        System.out.println("TEST: Withdraw Exceeding Overdraft Limit");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Balance: 1000, Overdraft: 500, Available: 1500");

        try {
            account.withdraw(new Money(1600.0));
            System.out.println("  FAIL: Should throw exception for exceeding overdraft\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented exceeding overdraft limit\n");
        }
    }

    private static void testWithdrawFromFrozenAccount() {
        System.out.println("TEST: Withdraw from Frozen Account");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.FROZEN, new Money(500.0));

        try {
            account.withdraw(new Money(300.0));
            System.out.println("  FAIL: Should throw exception for frozen account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented withdrawal from frozen account\n");
        }
    }

    private static void testSetCustomer() {
        System.out.println("TEST: Set Customer");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        account.setCustomer(customer);
        System.out.println("  Customer Name: " + account.getCustomer().getFullName());
        if (account.getCustomer().equals(customer)) {
            System.out.println("  PASS: Customer set successfully\n");
        } else {
            System.out.println("  FAIL: Customer not set correctly\n");
        }
    }

    private static void testSetBalance() {
        System.out.println("TEST: Set Balance");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        account.setBalance(new Money(2000.0));
        System.out.println("  New Balance: " + account.getBalance().getAmountAsDouble());
        if (account.getBalance().getAmountAsDouble() == 2000.0) {
            System.out.println("  PASS: Balance set successfully\n");
        } else {
            System.out.println("  FAIL: Balance not set correctly\n");
        }
    }

    private static void testSetState() {
        System.out.println("TEST: Set State");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        account.setState(AccountState.FROZEN);
        System.out.println("  New State: " + account.getState());
        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: State set successfully\n");
        } else {
            System.out.println("  FAIL: State not set correctly\n");
        }
    }

    private static void testSetId() {
        System.out.println("TEST: Set ID");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        account.setId("custom-account-id-456");
        System.out.println("  ID: " + account.getId());
        if ("custom-account-id-456".equals(account.getId())) {
            System.out.println("  PASS: ID set successfully\n");
        } else {
            System.out.println("  FAIL: ID not set correctly\n");
        }
    }

    private static void testClose() {
        System.out.println("TEST: Close Account");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Initial State: " + account.getState());
        account.close();
        System.out.println("  State after close: " + account.getState());

        if (account.getState() == AccountState.CLOSED) {
            System.out.println("  PASS: Account closed successfully\n");
        } else {
            System.out.println("  FAIL: Account not closed correctly\n");
        }
    }

    private static void testFreeze() {
        System.out.println("TEST: Freeze Account");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        System.out.println("  Initial State: " + account.getState());
        account.freeze();
        System.out.println("  State after freeze: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: Account frozen successfully\n");
        } else {
            System.out.println("  FAIL: Account not frozen correctly\n");
        }
    }

    private static void testTouchOnOverdraftLimitChange() {
        System.out.println("TEST: Touch on Overdraft Limit Change");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.setOverdraftLimit(new Money(1000.0));
        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on overdraft limit change\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnWithdraw() {
        System.out.println("TEST: Touch on Withdraw");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.withdraw(new Money(100.0));
        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on withdraw\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnDeposit() {
        System.out.println("TEST: Touch on Deposit");
        CurrentAccount account = new CurrentAccount(new Money(1000.0), AccountState.ACTIVE, new Money(500.0));

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.deposit(new Money(100.0));
        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on deposit\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }
}