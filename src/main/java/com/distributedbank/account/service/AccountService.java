package com.distributedbank.account.service;

import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import com.distributedbank.audit.service.AuditService;

public class AccountService {

    private AccountDAO accountDAO;
    private CustomerDAO customerDAO;
    private AuditService auditService;

    public AccountService(AccountDAO accountDAO, CustomerDAO customerDAO, AuditService auditService) {
        this.accountDAO = accountDAO;
        this.customerDAO = customerDAO;
        this.auditService = auditService;
    }

    /**
     * Open a new account
     * First saves customer, then creates and saves account
     */
    public Account openAccount(String type, Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        // First, save the customer to database
        customerDAO.save(customer);

        Account account = null;
        Money initialBalance = new Money(java.math.BigDecimal.ZERO, "USD");

        if ("SAVINGS".equals(type)) {
            account = new SavingsAccount(initialBalance, AccountState.ACTIVE, 0.03);
        } else if ("CURRENT".equals(type)) {
            Money overdraftLimit = new Money(java.math.BigDecimal.valueOf(1000), "USD");
            account = new CurrentAccount(initialBalance, AccountState.ACTIVE, overdraftLimit);
        } else {
            throw new IllegalArgumentException("Invalid account type");
        }

        account.setCustomer(customer);
        accountDAO.save(account, null); // branchId can be null

        return account;
    }

    /**
     * Close an account
     */
    public void closeAccount(String accountId) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }

        account.close();
        accountDAO.update(account);
    }

    /**
     * Deposit money into account
     */
    public void deposit(String accountId, Money amount) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }

        account.deposit(amount);
        accountDAO.update(account);
    }

    /**
     * Withdraw money from account
     */
    public void withdraw(String accountId, Money amount) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }

        account.withdraw(amount);
        accountDAO.update(account);
    }

    /**
     * Get account by ID
     */
    public Account getAccount(String accountId) {
        return accountDAO.findById(accountId);
    }
}