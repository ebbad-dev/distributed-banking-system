package com.distributedbank.account.model;

import com.distributedbank.common.Money;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(Money balance, AccountState state, double interestRate) {
        super(balance, state);
        this.interestRate = interestRate;
    }

    public double getInterestRate() { return interestRate; }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
        this.touch();
    }

    @Override
    public void withdraw(Money amount) {
        if (getState() != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (getBalance().isLessThan(amount)) {
            throw new IllegalArgumentException("Insufficient funds");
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
        return getBalance().getAmountAsDouble() * interestRate;
    }
}