package com.distributedbank.transaction.model;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;

public class AccountTest extends Account {

    private final String id;

    public AccountTest(String id, Money balance, AccountState state) {
        super(balance, state);
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public double calculateInterest() {
        return 0;
    }
}
