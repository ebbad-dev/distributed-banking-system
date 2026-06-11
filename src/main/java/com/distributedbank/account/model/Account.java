package com.distributedbank.account.model;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;

public abstract class Account extends BaseEntity {
    private Customer customer;
    private Money balance;
    private AccountState state;

    public Account(Money balance, AccountState state) {
        super();
        this.balance = balance;
        this.state = state;
        this.customer = null;
    }

    public Customer getCustomer() { return customer; }
    public Money getBalance() { return balance; }
    public AccountState getState() { return state; }

    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setBalance(Money balance) { this.balance = balance; }
    public void setState(AccountState state) {
        this.state = state;
        this.touch();
    }

    // CRITICAL FIX: Make setId public for DAO to set ID from database
    public void setId(String id) {
        super.setId(id);
    }

    public void deposit(Money amount) {
        if (state == AccountState.CLOSED) {
            throw new IllegalStateException("Cannot deposit to closed account");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        this.balance = this.balance.add(amount);
        this.touch();
    }

    public void withdraw(Money amount) {
        if (state != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (balance.isLessThan(amount)) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        this.balance = this.balance.subtract(amount);
        this.touch();
    }

    public abstract double calculateInterest();

    public void close() {
        this.state = AccountState.CLOSED;
        this.touch();
    }

    public void freeze() {
        this.state = AccountState.FROZEN;
        this.touch();
    }
}