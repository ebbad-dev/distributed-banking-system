package com.distributedbank.account.model;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.account.model.Customer;
import com.distributedbank.account.model.SavingsAccount;
import com.distributedbank.common.Money;
import java.time.LocalDateTime;

public class AccountTest {

    public static void main(String[] args) {
        System.out.println("=== Account Abstract Class Tests ===\n");

        testAccountConstructor();
        testGetCustomer();
        testSetCustomer();
        testSetCustomerNull();
        testGetBalance();
        testSetBalance();
        testGetState();
        testSetState();
        testGetId();
        testSetId();
        testGetCreatedAt();
        testGetUpdatedAt();
        testDepositToActiveAccount();
        testDepositToFrozenAccount();
        testDepositToClosedAccount();
        testDepositNegativeAmount();
        testDepositZeroAmount();
        testWithdrawFromActiveAccount();
        testWithdrawFromFrozenAccount();
        testWithdrawFromClosedAccount();
        testWithdrawInsufficientFunds();
        testClose();
        testCloseFromFrozen();
        testCloseAlreadyClosed();
        testFreeze();
        testFreezeFromClosed();
        testFreezeAlreadyFrozen();
        testTouchOnSetState();
        testTouchOnClose();
        testTouchOnFreeze();
        testTouchOnDeposit();
        testTouchOnWithdraw();
        testAbstractCalculateInterest();
        testStateTransitions();

        System.out.println("\n=== All Account Tests Completed ===");
    }

    private static void testAccountConstructor() {
        System.out.println("TEST: Account Constructor");

        Money balance = new Money(1000.0);
        Account account = new SavingsAccount(balance, AccountState.ACTIVE, 0.05);

        System.out.println("  Balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  State: " + account.getState());
        System.out.println("  Customer: " + account.getCustomer());
        System.out.println("  ID: " + account.getId());
        System.out.println("  CreatedAt: " + account.getCreatedAt());
        System.out.println("  UpdatedAt: " + account.getUpdatedAt());

        if (account.getBalance().getAmountAsDouble() == 1000.0 &&
                account.getState() == AccountState.ACTIVE &&
                account.getCustomer() == null &&
                account.getId() != null &&
                account.getCreatedAt() != null &&
                account.getUpdatedAt() != null) {
            System.out.println("  PASS: Account constructed correctly\n");
        } else {
            System.out.println("  FAIL: Account construction failed\n");
        }
    }

    private static void testGetCustomer() {
        System.out.println("TEST: getCustomer()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);
        Customer customer = account.getCustomer();

        System.out.println("  Initial customer: " + customer);

        if (customer == null) {
            System.out.println("  PASS: Initial customer is null as expected\n");
        } else {
            System.out.println("  FAIL: Customer should be null initially\n");
        }
    }

    private static void testSetCustomer() {
        System.out.println("TEST: setCustomer()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);
        Customer customer = new Customer("Jane Smith", "jane@example.com", "hash456");

        account.setCustomer(customer);

        System.out.println("  Customer name: " + account.getCustomer().getFullName());
        System.out.println("  Customer email: " + account.getCustomer().getEmail());

        if (account.getCustomer() == customer) {
            System.out.println("  PASS: Customer set successfully\n");
        } else {
            System.out.println("  FAIL: Customer not set correctly\n");
        }
    }

    private static void testSetCustomerNull() {
        System.out.println("TEST: setCustomer(null)");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        account.setCustomer(customer);
        System.out.println("  Customer set: " + account.getCustomer().getFullName());

        account.setCustomer(null);
        System.out.println("  Customer after null: " + account.getCustomer());

        if (account.getCustomer() == null) {
            System.out.println("  PASS: Customer set to null successfully\n");
        } else {
            System.out.println("  FAIL: Customer should be null\n");
        }
    }

    private static void testGetBalance() {
        System.out.println("TEST: getBalance()");

        Money initialBalance = new Money(2500.0);
        Account account = new SavingsAccount(initialBalance, AccountState.ACTIVE, 0.05);

        Money retrievedBalance = account.getBalance();
        System.out.println("  Balance: " + retrievedBalance.getAmountAsDouble());

        if (retrievedBalance.getAmountAsDouble() == 2500.0) {
            System.out.println("  PASS: Balance retrieved correctly\n");
        } else {
            System.out.println("  FAIL: Balance retrieval failed\n");
        }
    }

    private static void testSetBalance() {
        System.out.println("TEST: setBalance()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial balance: " + account.getBalance().getAmountAsDouble());

        account.setBalance(new Money(3500.0));

        System.out.println("  New balance: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 3500.0) {
            System.out.println("  PASS: Balance set successfully\n");
        } else {
            System.out.println("  FAIL: Balance not set correctly\n");
        }
    }

    private static void testGetState() {
        System.out.println("TEST: getState()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        AccountState state = account.getState();
        System.out.println("  State: " + state);

        if (state == AccountState.FROZEN) {
            System.out.println("  PASS: State retrieved correctly\n");
        } else {
            System.out.println("  FAIL: State retrieval failed\n");
        }
    }

    private static void testSetState() {
        System.out.println("TEST: setState()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.setState(AccountState.FROZEN);

        System.out.println("  New state: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: State set successfully\n");
        } else {
            System.out.println("  FAIL: State not set correctly\n");
        }
    }

    private static void testGetId() {
        System.out.println("TEST: getId()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        String id = account.getId();
        System.out.println("  Generated ID: " + id);

        if (id != null && !id.isEmpty()) {
            System.out.println("  PASS: ID generated and retrieved successfully\n");
        } else {
            System.out.println("  FAIL: ID not generated\n");
        }
    }

    private static void testSetId() {
        System.out.println("TEST: setId()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        String customId = "ACCOUNT-123456";
        account.setId(customId);

        System.out.println("  Custom ID: " + account.getId());

        if (customId.equals(account.getId())) {
            System.out.println("  PASS: ID set successfully\n");
        } else {
            System.out.println("  FAIL: ID not set correctly\n");
        }
    }

    private static void testGetCreatedAt() {
        System.out.println("TEST: getCreatedAt()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime createdAt = account.getCreatedAt();
        System.out.println("  CreatedAt: " + createdAt);

        if (createdAt != null) {
            System.out.println("  PASS: CreatedAt timestamp exists\n");
        } else {
            System.out.println("  FAIL: CreatedAt timestamp is null\n");
        }
    }

    private static void testGetUpdatedAt() {
        System.out.println("TEST: getUpdatedAt()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime updatedAt = account.getUpdatedAt();
        System.out.println("  UpdatedAt: " + updatedAt);

        if (updatedAt != null) {
            System.out.println("  PASS: UpdatedAt timestamp exists\n");
        } else {
            System.out.println("  FAIL: UpdatedAt timestamp is null\n");
        }
    }

    private static void testDepositToActiveAccount() {
        System.out.println("TEST: deposit() to ACTIVE account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  Account state: " + account.getState());

        account.deposit(new Money(500.0));

        System.out.println("  Balance after deposit: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 1500.0) {
            System.out.println("  PASS: Deposit to ACTIVE account successful\n");
        } else {
            System.out.println("  FAIL: Deposit failed\n");
        }
    }

    private static void testDepositToFrozenAccount() {
        System.out.println("TEST: deposit() to FROZEN account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        System.out.println("  Initial balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  Account state: " + account.getState());

        account.deposit(new Money(500.0));

        System.out.println("  Balance after deposit: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 1500.0) {
            System.out.println("  PASS: Deposit to FROZEN account is allowed\n");
        } else {
            System.out.println("  FAIL: Deposit failed\n");
        }
    }

    private static void testDepositToClosedAccount() {
        System.out.println("TEST: deposit() to CLOSED account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.CLOSED, 0.05);

        System.out.println("  Account state: " + account.getState());

        try {
            account.deposit(new Money(500.0));
            System.out.println("  FAIL: Should throw IllegalStateException for CLOSED account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Deposit to CLOSED account correctly prevented\n");
        }
    }

    private static void testDepositNegativeAmount() {
        System.out.println("TEST: deposit() with negative amount");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        try {
            account.deposit(new Money(-500.0));
            System.out.println("  FAIL: Should throw IllegalArgumentException for negative amount\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Negative deposit correctly prevented\n");
        }
    }

    private static void testDepositZeroAmount() {
        System.out.println("TEST: deposit() with zero amount");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        try {
            account.deposit(new Money(0.0));
            System.out.println("  FAIL: Should throw IllegalArgumentException for zero amount\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Zero deposit correctly prevented\n");
        }
    }

    private static void testWithdrawFromActiveAccount() {
        System.out.println("TEST: withdraw() from ACTIVE account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  Account state: " + account.getState());

        account.withdraw(new Money(300.0));

        System.out.println("  Balance after withdrawal: " + account.getBalance().getAmountAsDouble());

        if (account.getBalance().getAmountAsDouble() == 700.0) {
            System.out.println("  PASS: Withdrawal from ACTIVE account successful\n");
        } else {
            System.out.println("  FAIL: Withdrawal failed\n");
        }
    }

    private static void testWithdrawFromFrozenAccount() {
        System.out.println("TEST: withdraw() from FROZEN account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        System.out.println("  Account state: " + account.getState());

        try {
            account.withdraw(new Money(300.0));
            System.out.println("  FAIL: Should throw IllegalStateException for FROZEN account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Withdrawal from FROZEN account correctly prevented\n");
        }
    }

    private static void testWithdrawFromClosedAccount() {
        System.out.println("TEST: withdraw() from CLOSED account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.CLOSED, 0.05);

        System.out.println("  Account state: " + account.getState());

        try {
            account.withdraw(new Money(300.0));
            System.out.println("  FAIL: Should throw IllegalStateException for CLOSED account\n");
        } catch (IllegalStateException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Withdrawal from CLOSED account correctly prevented\n");
        }
    }

    private static void testWithdrawInsufficientFunds() {
        System.out.println("TEST: withdraw() with insufficient funds");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Balance: " + account.getBalance().getAmountAsDouble());
        System.out.println("  Attempting to withdraw: 1500.0");

        try {
            account.withdraw(new Money(1500.0));
            System.out.println("  FAIL: Should throw IllegalArgumentException for insufficient funds\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  Exception caught: " + e.getMessage());
            System.out.println("  PASS: Insufficient funds correctly prevented\n");
        }
    }

    private static void testClose() {
        System.out.println("TEST: close()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.close();

        System.out.println("  State after close: " + account.getState());

        if (account.getState() == AccountState.CLOSED) {
            System.out.println("  PASS: Account closed successfully\n");
        } else {
            System.out.println("  FAIL: Account not closed correctly\n");
        }
    }

    private static void testCloseFromFrozen() {
        System.out.println("TEST: close() from FROZEN state");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.close();

        System.out.println("  State after close: " + account.getState());

        if (account.getState() == AccountState.CLOSED) {
            System.out.println("  PASS: Account closed from FROZEN state\n");
        } else {
            System.out.println("  FAIL: Account not closed correctly\n");
        }
    }

    private static void testCloseAlreadyClosed() {
        System.out.println("TEST: close() on already CLOSED account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.CLOSED, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.close();

        System.out.println("  State after close: " + account.getState());

        if (account.getState() == AccountState.CLOSED) {
            System.out.println("  PASS: State remains CLOSED\n");
        } else {
            System.out.println("  FAIL: Unexpected state change\n");
        }
    }

    private static void testFreeze() {
        System.out.println("TEST: freeze()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.freeze();

        System.out.println("  State after freeze: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: Account frozen successfully\n");
        } else {
            System.out.println("  FAIL: Account not frozen correctly\n");
        }
    }

    private static void testFreezeFromClosed() {
        System.out.println("TEST: freeze() from CLOSED state");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.CLOSED, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.freeze();

        System.out.println("  State after freeze: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: Account frozen from CLOSED state\n");
        } else {
            System.out.println("  FAIL: Account not frozen correctly\n");
        }
    }

    private static void testFreezeAlreadyFrozen() {
        System.out.println("TEST: freeze() on already FROZEN account");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.FROZEN, 0.05);

        System.out.println("  Initial state: " + account.getState());

        account.freeze();

        System.out.println("  State after freeze: " + account.getState());

        if (account.getState() == AccountState.FROZEN) {
            System.out.println("  PASS: State remains FROZEN\n");
        } else {
            System.out.println("  FAIL: Unexpected state change\n");
        }
    }

    private static void testTouchOnSetState() {
        System.out.println("TEST: touch() on setState()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.setState(AccountState.FROZEN);

        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on setState()\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnClose() {
        System.out.println("TEST: touch() on close()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.close();

        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on close()\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnFreeze() {
        System.out.println("TEST: touch() on freeze()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        LocalDateTime initialUpdatedAt = account.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        account.freeze();

        LocalDateTime newUpdatedAt = account.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on freeze()\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnDeposit() {
        System.out.println("TEST: touch() on deposit()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
            System.out.println("  PASS: Timestamp updated on deposit()\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnWithdraw() {
        System.out.println("TEST: touch() on withdraw()");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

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
            System.out.println("  PASS: Timestamp updated on withdraw()\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testAbstractCalculateInterest() {
        System.out.println("TEST: abstract calculateInterest() method");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        double interest = account.calculateInterest();
        System.out.println("  Calculated interest: " + interest);

        if (interest == 50.0) {
            System.out.println("  PASS: calculateInterest() implemented correctly in SavingsAccount\n");
        } else {
            System.out.println("  FAIL: Interest calculation incorrect\n");
        }
    }

    private static void testStateTransitions() {
        System.out.println("TEST: Complete state transitions");

        Account account = new SavingsAccount(new Money(1000.0), AccountState.ACTIVE, 0.05);

        System.out.println("  Initial state: " + account.getState());
        boolean step1 = account.getState() == AccountState.ACTIVE;

        account.freeze();
        System.out.println("  After freeze: " + account.getState());
        boolean step2 = account.getState() == AccountState.FROZEN;

        account.setState(AccountState.ACTIVE);
        System.out.println("  After reactivation: " + account.getState());
        boolean step3 = account.getState() == AccountState.ACTIVE;

        account.close();
        System.out.println("  After close: " + account.getState());
        boolean step4 = account.getState() == AccountState.CLOSED;

        if (step1 && step2 && step3 && step4) {
            System.out.println("  PASS: All state transitions work correctly\n");
        } else {
            System.out.println("  FAIL: State transitions failed\n");
        }
    }
}
