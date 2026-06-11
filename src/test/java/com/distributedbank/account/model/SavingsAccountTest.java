package com.distributedbank.account.model;
import com.distributedbank.account.model.SavingsAccount;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.account.model.Customer;
import com.distributedbank.common.Money;
import java.time.LocalDateTime;

public class SavingsAccountTest {

    public static void main(String[] args) {
        System.out.println("=== SavingsAccount Model Tests ===\n");

        testSavingsAccountCreation();
        testGetInterestRate();
        testSetInterestRate();
        testCalculateInterest();
        testDeposit();
        testDepositToClosedAccount();
        testDepositNegativeAmount();
        testDepositZeroAmount();
        testWithdraw();
        testWithdrawFromFrozenAccount();
        testWithdrawInsufficientFunds();
        testSetCustomer();
        testSetBalance();
        testSetState();
        testSetId();
        testClose();
        testFreeze();
        testTouchOnInterestRateChange();
        testTouchOnWithdraw();
        testTouchOnDeposit();

        System.out.println("\n=== All SavingsAccount Tests Completed ===");
    }

    private static void testSavingsAccountCreation() {
        System.out.println("TEST: SavingsAccount Creation");
        Money balance = new Money(1000.0);
        SavingsAccount account = new SavingsAccount(balance, AccountState.ACTIVE, 0.05);

        System.out.println("  Balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  State: " + account.getState());
        System.out.println("  Interest Rate: " + account.getInterestRate());
        System.out.println("  ID: " + account.getId());
        System.out.println("  PASS: SavingsAccount created successfully\n");
    }

    private static void testGetInterestRate() {
        System.out.println("TEST: Get Interest Rate");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        double rate = account.getInterestRate();
        System.out.println("  Interest Rate: " + rate);
        if (rate == 0.05) {
            System.out.println("  PASS: Interest rate retrieved correctly\n");
        } else {
            System.out.println("  FAIL: Interest rate incorrect\n");
        }
    }

    private static void testSetInterestRate() {
        System.out.println("TEST: Set Interest Rate");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        account.setInterestRate(0.07);
        System.out.println("  New Interest Rate: " + account.getInterestRate());
        if (account.getInterestRate() == 0.07) {
            System.out.println("  PASS: Interest rate updated successfully\n");
        } else {
            System.out.println("  FAIL: Interest rate not updated correctly\n");
        }
    }

    private static void testCalculateInterest() {
        System.out.println("TEST: Calculate Interest");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        double interest = account.calculateInterest();
        System.out.println("  Balance: 1000.0");
        System.out.println("  Interest Rate: 0.05");
        System.out.println("  Calculated Interest: " + interest);
        if (interest == 50.0) {
            System.out.println("  PASS: Interest calculated correctly (1000 * 0.05 = 50)\n");
        } else {
            System.out.println("  FAIL: Interest calculation incorrect\n");
        }
    }

    private static void testDeposit() {
        System.out.println("TEST: Deposit");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.CLOSED, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial Balance: " + account.getBalance().getAmountAsDouble());
        account.withdraw(new Money(300.0));
        System.out.println("  Balance after withdrawal: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 700.0) {
            System.out.println("  PASS: Withdrawal successful\n");
        } else {
            System.out.println("  FAIL: Withdrawal failed\n");
        }
    }

    private static void testWithdrawFromFrozenAccount() {
        System.out.println("TEST: Withdraw from Frozen Account");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        try {
            account.withdraw(new Money(300.0));
            System.out.println("  FAIL: Should throw exception for frozen account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented withdrawal from frozen account\n");
        }
    }

    private static void testWithdrawInsufficientFunds() {
        System.out.println("TEST: Withdraw Insufficient Funds");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        try {
            account.withdraw(new Money(1500.0));
            System.out.println("  FAIL: Should throw exception for insufficient funds\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception: " + e.getMessage());
            System.out.println("  PASS: Correctly prevented overdraft\n");
        }
    }

    private static void testSetCustomer() {
        System.out.println("TEST: Set Customer");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);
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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        account.setId("custom-account-id-123");
        System.out.println("  ID: " + account.getId());
        if ("custom-account-id-123".equals(account.getId())) {
            System.out.println("  PASS: ID set successfully\n");
        } else {
            System.out.println("  FAIL: ID not set correctly\n");
        }
    }

    private static void testClose() {
        System.out.println("TEST: Close Account");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial State: " + account.getState());
        account.freeze();
        System.out.println("  State after freeze: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: Account frozen successfully\n");
        } else {
            System.out.println("  FAIL: Account not frozen correctly\n");
        }
    }

    private static void testTouchOnInterestRateChange() {
        System.out.println("TEST: Touch on Interest Rate Change");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.setInterestRate(0.07);
        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on interest rate change\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnWithdraw() {
        System.out.println("TEST: Touch on Withdraw");
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
        SavingsAccount account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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