package com.distributedbank.transaction.model;

import com.distributedbank.account.model.Account;
import com.distributedbank.audit.service.AuditService;
import com.distributedbank.common.Money;
import com.distributedbank.concurrency.*;
import com.distributedbank.failure.model.FailureSimulator;

public class InterBankTransaction extends Transaction {

    private final String destinationBankId;

    // Inter-bank specific progress flags
    private boolean remoteSent      = false;
    private boolean remoteConfirmed = false;

    public InterBankTransaction(Money amount, Account source, Account destination, String destinationBankId) {
        super(amount, source, destination);
        this.destinationBankId = destinationBankId;
    }

    public String getDestinationBankId() {
        return destinationBankId;
    }

    @Override
    public void execute() throws Exception {
        if (!isValid()) {
            throw new IllegalStateException("Invalid inter-bank transaction");
        }

        setState(TransactionState.PENDING);
        DeadlockDetector deadlockDetector = DeadlockDetector.getInstance();

        if (deadlockDetector.detectDeadlock()) {  // ✅ use the instance
            throw new Exception("Potential deadlock detected");
        }

        LockManager lockManager = LockManager.getInstance();

        lockManager.acquireLock(sourceAccount.getId());  // ✅ use instance


        try {
            // 1. Debit local source account
            sourceAccount.withdraw(amount);
            sourceDebited = true;

            // 2. Send to remote bank (simulated)
            if (sendToRemoteBank()) {
                remoteSent = true;

                // 3. Wait for confirmation
                if (receiveConfirmationFromRemote()) {
                    remoteConfirmed = true;
                    complete();
                } else {
                    throw new Exception("Remote bank confirmation failed");
                }
            } else {
                throw new Exception("Failed to send transaction to remote bank");
            }
        } catch (Exception e) {
            rollback();
            fail(e.getMessage());
            FailureSimulator.getInstance().simulateNetworkFailure();  // optional chaos testing
            throw e;
        } finally {
           lockManager.releaseLock(sourceAccount.getId());  // ✅ use instance
            
        }
    }

    // Simulated remote communication
    private boolean sendToRemoteBank() {
        return true;  // simulate success
    }

    private boolean receiveConfirmationFromRemote() {
        return Math.random() > 0.15;
    }

    private boolean requestRemoteReversal() {
        return Math.random() > 0.1;
    }

    @Override
    public void rollback() {
        boolean remoteOk = true;
        boolean localOk = true;

        if (remoteConfirmed) {
            if (!requestRemoteReversal()) {
                remoteOk = false;
            } else {
                remoteConfirmed = false;
            }
        } else if (remoteSent) {
            remoteSent = false;
        }

        super.rollback();

        if (remoteOk && localOk) {
            AuditService.recordTransaction(this, "Rollback completed");
        } else {
            setState(TransactionState.FAILED);
            AuditService.recordTransaction(this,
                    "Rollback incomplete ");
        }
    }

    @Override
    public boolean isValid() {
        return super.isValid()
                && sourceAccount.getBalance().compareTo(amount) >= 0
                && !sourceAccount.getId().equals(destinationAccount.getId());
    }
}