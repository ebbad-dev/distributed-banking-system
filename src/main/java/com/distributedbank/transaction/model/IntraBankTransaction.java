package com.distributedbank.transaction.model;

import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import com.distributedbank.concurrency.LockManager;
import com.distributedbank.transaction.model.TransactionState;

public class IntraBankTransaction extends Transaction {

    public IntraBankTransaction(Money amount, Account source, Account destination) {
        super(amount, source, destination);
    }

    @Override
    public void execute() throws Exception {
        if (!isValid()) {
            throw new IllegalStateException("Invalid intra-bank transaction");
        }

        setState(TransactionState.PENDING);

        String sourceId = sourceAccount.getId();
        String destId   = destinationAccount.getId();

        String lock1 = sourceId.compareTo(destId) < 0 ? sourceId : destId;
        String lock2 = sourceId.compareTo(destId) < 0 ? destId : sourceId;

        LockManager lockManager = LockManager.getInstance();

        lockManager.acquireLock(lock1);
        try {
            lockManager.acquireLock(lock2);
            try {
                sourceAccount.withdraw(amount);
                sourceDebited = true;
        destinationAccount.deposit(amount);
        destinationCredited = true;

        complete();
    }   finally {
        lockManager.releaseLock(lock2);
    }
}       finally {
        lockManager.releaseLock(lock1);}
    }


    @Override
    public boolean isValid() {
        return super.isValid()
                && sourceAccount.getBalance().compareTo(amount) >= 0
                && sourceAccount.getState() == AccountState.ACTIVE
                && destinationAccount.getState() == AccountState.ACTIVE
                && !sourceAccount.getId().equals(destinationAccount.getId());
    }}
