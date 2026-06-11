package com.distributedbank.account.controller;

import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;

import java.math.BigDecimal;

/**
 * AccountController - Business Logic Layer
 * Handles all business rules, validations, and complex operations for accounts
 * Part of the Account Module in the distributed banking system
 */
public class AccountController {

    private AccountDAO accountDAO;
    private CustomerDAO customerDAO;

    // Business rule constants
    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("10.00");
    private static final BigDecimal MAXIMUM_DEPOSIT = new BigDecimal("50000.00");
    private static final BigDecimal MAXIMUM_WITHDRAWAL = new BigDecimal("10000.00");
    private static final double DEFAULT_SAVINGS_INTEREST_RATE = 0.03; // 3%
    private static final BigDecimal DEFAULT_OVERDRAFT_LIMIT = new BigDecimal("1000.00");
    private static final String DEFAULT_CURRENCY = "USD";

    public AccountController(AccountDAO accountDAO, CustomerDAO customerDAO) {
        this.accountDAO = accountDAO;
        this.customerDAO = customerDAO;
    }

    /**
     * Create a new account with validation
     * @param customerId The customer who will own the account
     * @param accountType "SAVINGS" or "CURRENT"
     * @param branchId The branch where account is created (can be null)
     * @param initialDeposit Initial deposit amount (can be null for zero balance)
     * @return The newly created account
     */
    public Account createAccount(String customerId, String accountType, String branchId, 
                                 BigDecimal initialDeposit) {
        
        // Validate customer exists
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found with ID: " + customerId);
        }

        // Validate account type
        if (!accountType.equals("SAVINGS") && !accountType.equals("CURRENT")) {
            throw new IllegalArgumentException("Invalid account type. Must be SAVINGS or CURRENT");
        }

        // Validate initial deposit
        if (initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative");
        }

        // Set initial balance
        Money initialBalance = initialDeposit != null ? 
            new Money(initialDeposit, DEFAULT_CURRENCY) : 
            new Money(BigDecimal.ZERO, DEFAULT_CURRENCY);

        // Create account based on type
        Account account;
        if ("SAVINGS".equals(accountType)) {
            account = new SavingsAccount(initialBalance, AccountState.ACTIVE, DEFAULT_SAVINGS_INTEREST_RATE);
        } else {
            Money overdraftLimit = new Money(DEFAULT_OVERDRAFT_LIMIT, DEFAULT_CURRENCY);
            account = new CurrentAccount(initialBalance, AccountState.ACTIVE, overdraftLimit);
        }

        account.setCustomer(customer);

        // Save to database
        accountDAO.save(account, branchId);
        
        return account;
    }

    /**
     * Get account by ID with validation
     * @param accountId The account ID to retrieve
     * @return The account
     */
    public Account getAccount(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be null or empty");
        }

        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        return account;
    }

    /**
     * Update an account with business validation
     * @param account The account to update
     */
    public void updateAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        // Validate account exists
        Account existingAccount = accountDAO.findById(account.getId());
        if (existingAccount == null) {
            throw new IllegalArgumentException("Account not found: " + account.getId());
        }

        // Business rule: Cannot modify closed accounts
        if (existingAccount.getState() == AccountState.CLOSED) {
            throw new IllegalStateException("Cannot modify closed account");
        }

        // Update in database
        accountDAO.update(account);
    }

    /**
     * Deposit money into an account with validation
     * @param accountId The account to deposit into
     * @param amount The amount to deposit
     * @param currency The currency of the deposit
     */
    public void deposit(String accountId, BigDecimal amount, String currency) {
        
        // Validate inputs
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be null or empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        // Get account
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        // Validate account state
        if (account.getState() == AccountState.CLOSED) {
            throw new IllegalStateException("Cannot deposit to closed account");
        }

        // Validate maximum deposit limit
        if (amount.compareTo(MAXIMUM_DEPOSIT) > 0) {
            throw new IllegalArgumentException(
                "Deposit amount exceeds maximum limit of " + MAXIMUM_DEPOSIT
            );
        }

        // Validate currency matches
        if (!currency.equals(account.getBalance().getCurrency())) {
            throw new IllegalArgumentException(
                "Currency mismatch. Account currency is " + account.getBalance().getCurrency()
            );
        }

        // Perform deposit
        Money depositAmount = new Money(amount, currency);
        account.deposit(depositAmount);
        accountDAO.update(account);
    }

    /**
     * Withdraw money from an account with validation
     * @param accountId The account to withdraw from
     * @param amount The amount to withdraw
     * @param currency The currency of the withdrawal
     */
    public void withdraw(String accountId, BigDecimal amount, String currency) {
        
        // Validate inputs
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be null or empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        // Get account
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        // Validate account state
        if (account.getState() != AccountState.ACTIVE) {
            throw new IllegalStateException(
                "Account must be ACTIVE to withdraw. Current state: " + account.getState()
            );
        }

        // Validate maximum withdrawal limit
        if (amount.compareTo(MAXIMUM_WITHDRAWAL) > 0) {
            throw new IllegalArgumentException(
                "Withdrawal amount exceeds maximum limit of " + MAXIMUM_WITHDRAWAL
            );
        }

        // Validate currency matches
        if (!currency.equals(account.getBalance().getCurrency())) {
            throw new IllegalArgumentException(
                "Currency mismatch. Account currency is " + account.getBalance().getCurrency()
            );
        }

        // Check sufficient funds
        Money withdrawAmount = new Money(amount, currency);
        if (!hasSufficientFunds(account, withdrawAmount)) {
            throw new IllegalArgumentException("Insufficient funds for withdrawal");
        }

        // Perform withdrawal
        account.withdraw(withdrawAmount);
        accountDAO.update(account);
    }

    /**
     * Freeze an account
     * @param accountId The account to freeze
     */
    public void freezeAccount(String accountId) {
        Account account = getAccount(accountId);

        if (account.getState() == AccountState.CLOSED) {
            throw new IllegalStateException("Cannot freeze a closed account");
        }

        if (account.getState() == AccountState.FROZEN) {
            throw new IllegalStateException("Account is already frozen");
        }

        account.freeze();
        accountDAO.update(account);
    }

    /**
     * Unfreeze an account (reactivate)
     * @param accountId The account to unfreeze
     */
    public void unfreezeAccount(String accountId) {
        Account account = getAccount(accountId);

        if (account.getState() != AccountState.FROZEN) {
            throw new IllegalStateException("Account is not frozen");
        }

        account.setState(AccountState.ACTIVE);
        accountDAO.update(account);
    }

    /**
     * Close an account
     * @param accountId The account to close
     */
    public void closeAccount(String accountId) {
        Account account = getAccount(accountId);

        if (account.getState() == AccountState.CLOSED) {
            throw new IllegalStateException("Account is already closed");
        }

        // Business rule: Account must have zero or positive balance to close
        if (account.getBalance().getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                "Cannot close account with negative balance. Please clear the balance first."
            );
        }

        account.close();
        accountDAO.update(account);
    }

    /**
     * Calculate and apply interest for savings accounts
     * @param accountId The savings account to apply interest to
     * @return The amount of interest applied
     */
    public Money calculateAndApplyInterest(String accountId) {
        Account account = getAccount(accountId);

        if (!(account instanceof SavingsAccount)) {
            throw new IllegalArgumentException("Interest can only be applied to savings accounts");
        }

        if (account.getState() != AccountState.ACTIVE) {
            throw new IllegalStateException("Interest can only be applied to active accounts");
        }

        SavingsAccount savingsAccount = (SavingsAccount) account;
        double interestAmount = savingsAccount.calculateInterest();
        
        Money interest = new Money(
            BigDecimal.valueOf(interestAmount), 
            account.getBalance().getCurrency()
        );

        // Apply interest as a deposit
        account.deposit(interest);
        accountDAO.update(account);

        return interest;
    }

    /**
     * Update interest rate for a savings account
     * @param accountId The savings account to update
     * @param newRate The new interest rate (between 0 and 1)
     */
    public void updateInterestRate(String accountId, double newRate) {
        if (newRate < 0 || newRate > 1) {
            throw new IllegalArgumentException("Interest rate must be between 0 and 1 (0% to 100%)");
        }

        Account account = getAccount(accountId);

        if (!(account instanceof SavingsAccount)) {
            throw new IllegalArgumentException("Interest rate can only be set for savings accounts");
        }

        SavingsAccount savingsAccount = (SavingsAccount) account;
        savingsAccount.setInterestRate(newRate);
        accountDAO.update(account);
    }

    /**
     * Update overdraft limit for a current account
     * @param accountId The current account to update
     * @param newLimit The new overdraft limit
     */
    public void updateOverdraftLimit(String accountId, BigDecimal newLimit) {
        if (newLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }

        Account account = getAccount(accountId);

        if (!(account instanceof CurrentAccount)) {
            throw new IllegalArgumentException("Overdraft limit can only be set for current accounts");
        }

        CurrentAccount currentAccount = (CurrentAccount) account;
        Money newOverdraftLimit = new Money(newLimit, account.getBalance().getCurrency());
        currentAccount.setOverdraftLimit(newOverdraftLimit);
        accountDAO.update(account);
    }

    /**
     * Get the current balance of an account
     * @param accountId The account ID
     * @return The current balance
     */
    public Money getBalance(String accountId) {
        Account account = getAccount(accountId);
        return account.getBalance();
    }

    /**
     * Get available balance (including overdraft for current accounts)
     * @param accountId The account ID
     * @return The available balance
     */
    public Money getAvailableBalance(String accountId) {
        Account account = getAccount(accountId);

        if (account instanceof CurrentAccount) {
            CurrentAccount currentAccount = (CurrentAccount) account;
            return account.getBalance().add(currentAccount.getOverdraftLimit());
        }

        return account.getBalance();
    }

    /**
     * Validate that an account belongs to a specific customer
     * @param accountId The account ID
     * @param customerId The customer ID
     * @return true if the account belongs to the customer
     */
    public boolean validateAccountOwnership(String accountId, String customerId) {
        Account account = getAccount(accountId);
        return account.getCustomer() != null && 
               account.getCustomer().getId().equals(customerId);
    }

    /**
     * Check if an account can be deleted
     * @param accountId The account ID
     * @return true if the account can be deleted
     */
    public boolean canDeleteAccount(String accountId) {
        Account account = getAccount(accountId);
        
        // Business rules for deletion:
        // 1. Account must be closed
        // 2. Balance must be zero
        return account.getState() == AccountState.CLOSED && 
               account.getBalance().getAmount().compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Check if account has sufficient funds (including overdraft for current accounts)
     * @param account The account to check
     * @param amount The amount needed
     * @return true if sufficient funds available
     */
    private boolean hasSufficientFunds(Account account, Money amount) {
        if (account instanceof CurrentAccount) {
            CurrentAccount currentAccount = (CurrentAccount) account;
            Money availableBalance = account.getBalance().add(currentAccount.getOverdraftLimit());
            return !availableBalance.isLessThan(amount);
        }

        return !account.getBalance().isLessThan(amount);
    }
}
