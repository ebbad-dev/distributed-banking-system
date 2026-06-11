package com.distributedbank.transaction.service;

import com.distributedbank.transaction.model.Transaction;

public class TransactionValidator {

    public boolean validate(Transaction t) {
        if (t == null) {
            return false;
        }
        // isValid() already contains all the required checks (amount, state, balance, active accounts, same-account check)
        return t.isValid();
    }
}