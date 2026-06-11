package com.distributedbank.transaction.model;

import com.distributedbank.transaction.model.TransactionState;
import com.distributedbank.audit.service.AuditService;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;

public abstract class Transaction extends BaseEntity {

    protected final Money amount;
    protected TransactionState state;
    protected final Account sourceAccount;
    protected final Account destinationAccount;

    // Progress tracking flags
    protected boolean sourceDebited = false;
    protected boolean destinationCredited = false;

    public Transaction(Money amount, Account sourceAccount, Account destinationAccount) {
        super();
        this.amount = amount;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.state = TransactionState.INITIATED;
        touch();  // ensure updatedAt
    }

    // Getters
    public Money getAmount() {
        return amount;
    }

    public TransactionState getState() {
        return state;
    }

    public Account getSourceAccount() {
        return sourceAccount;
    }

    public Account getDestinationAccount() {
        return destinationAccount;
    }

    protected void setState(TransactionState newState) {
        this.state = newState;
        touch();  // keep updatedAt current
    }

    public abstract void execute() throws Exception;

    public boolean isValid() {
        return amount.isPositive() && state == TransactionState.INITIATED;
    }


    public void fail(String reason) {
        if (state != TransactionState.COMPLETED && state != TransactionState.ROLLED_BACK) {
            setState(TransactionState.FAILED);
        }
        AuditService.recordTransaction(this, "Failed: " + reason);
    }

    //Marks transaction as successfully completed
    public void complete() {
        setState(TransactionState.COMPLETED);
        AuditService.recordTransaction(this, "Completed successfully");
    }

    public void rollback() {
        boolean rollbackSuccessful = true;

        if (destinationCredited) {
            try {
                if (destinationAccount.getState() == AccountState.ACTIVE &&
                        destinationAccount.getBalance().compareTo(amount) >= 0) {
                    destinationAccount.withdraw(amount);
                    destinationCredited = false;
                } else {
                    rollbackSuccessful = false;
                }
            } catch (Exception e) {
                rollbackSuccessful = false;
            }
        }

        if (sourceDebited) {
            try {
                if (sourceAccount.getState() == AccountState.ACTIVE) {
                    sourceAccount.deposit(amount);
                    sourceDebited = false;
                } else {
                    rollbackSuccessful = false;
                }
            } catch (Exception e) {
                rollbackSuccessful = false;
            }
        }

        if (rollbackSuccessful) {
            setState(TransactionState.ROLLED_BACK);
            AuditService.recordTransaction(this, "Rollback completed successfully");
        } else {
            setState(TransactionState.FAILED);
            AuditService.recordTransaction(this, "Rollback incomplete — manual reconciliation needed");
        }
    }
}