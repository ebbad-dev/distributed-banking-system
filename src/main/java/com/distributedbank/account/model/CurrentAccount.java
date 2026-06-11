package com.distributedbank.account.model;

import com.distributedbank.common.Money;

public class CurrentAccount extends Account {
    private Money overdraftLimit;

    public CurrentAccount(Money balance, AccountState state, Money overdraftLimit) {
        super(balance, state);
        this.overdraftLimit = overdraftLimit;
    }

    public Money getOverdraftLimit() { return overdraftLimit; }

    public void setOverdraftLimit(Money overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
        this.touch();
    }

    @Override
    public void withdraw(Money amount) {
        if (getState() != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        Money availableBalance = getBalance().add(overdraftLimit);
        if (availableBalance.isLessThan(amount)) {
            throw new IllegalArgumentException("Insufficient funds including overdraft limit");
        }
        setBalance(getBalance().subtract(amount));
        this.touch();
    }

    @Override
    public void deposit(Money amount) {
        if (getState() == AccountState.CLOSED) {
            throw new IllegalStateException("Cannot deposit to closed account");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        setBalance(getBalance().add(amount));
        this.touch();
    }

    @Override
    public double calculateInterest() {
        return 0.0;
    }
}