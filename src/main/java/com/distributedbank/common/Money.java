package com.distributedbank.common;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Money implements Comparable<Money>, Serializable {

    private final BigDecimal amount;
    private final String currency;

    private static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    public Money(BigDecimal amount, String currency) {
        this.amount = amount.setScale(2, ROUNDING);
        this.currency = currency;
    }

    public Money(double amount) {
        this(BigDecimal.valueOf(amount), "USD");
    }
    
    public Money(double amount, String currency) {
        this(BigDecimal.valueOf(amount), currency);
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO, "USD");
    }

    public Money add(Money m) {
        checkCurrency(m);
        return new Money(this.amount.add(m.amount), this.currency);
    }

    public Money subtract(Money m) {
        checkCurrency(m);
        return new Money(this.amount.subtract(m.amount), this.currency);
    }

    public boolean isGreaterThan(Money m) {
        checkCurrency(m);
        return this.amount.compareTo(m.amount) > 0;
    }

    public boolean isLessThan(Money m) {
        checkCurrency(m);
        return this.amount.compareTo(m.amount) < 0;
    }

    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return this.amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public double getAmountAsDouble() {
        return amount.doubleValue();
    }

    public String getCurrency() {
        return currency;
    }

    private void checkCurrency(Money m) {
        if (!this.currency.equals(m.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + this.currency + " vs " + m.currency);
        }
    }

    @Override
    public int compareTo(Money o) {
        checkCurrency(o);
        return this.amount.compareTo(o.amount);
    }

    @Override
    public String toString() {
        return String.format("%s %s", currency, amount.toString());
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return amount.equals(money.amount) && currency.equals(money.currency);
    }
}
//Represents an immutable monetary value to ensure precision in financial calculations. 
// Used by Account class (to store balances) and Transaction class (to calculate totals).
