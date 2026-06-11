package com.distributedbank.transaction.service;

import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.audit.service.AuditService;
import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import com.distributedbank.transaction.dao.TransactionDAO;
import com.distributedbank.transaction.service.TransactionValidator;
import com.distributedbank.concurrency.DeadlockDetector;
import com.distributedbank.failure.service.FailureService;
import com.distributedbank.failure.service.RecoveryManager;

import java.lang.reflect.Method;

public class TransactionService {

    private final TransactionDAO dao;

    public TransactionService(AccountDAO accountDAO) {
    this.dao = new TransactionDAO(accountDAO);
}

    private final TransactionValidator validator = new TransactionValidator();

    public void initiateTransaction(Transaction t) {
        if (!validator.validate(t)) {
            t.fail("Validation failed");
            AuditService.recordTransaction(t, "Validation failed");   // ← NEW LINE: audit the failure
            try { dao.save(t); }
            catch (Exception ignored) {}
                return;
            }

        try {
            dao.save(t);
            AuditService.recordTransaction(t, "Transaction initiated");
        } catch (Exception e) {
            t.fail("Failed to save transaction");
        }
    }

    public void processTransaction(Transaction t) {
        if (t.getState() != TransactionState.INITIATED &&
                t.getState() != TransactionState.PENDING) {
            return;
        }

        // Call protected setState(PENDING) using reflection
        try {
            Method setState = Transaction.class.getDeclaredMethod("setState", TransactionState.class);
            setState.setAccessible(true);
            setState.invoke(t, TransactionState.PENDING);
        } catch (Exception e) {
            t.fail("Cannot change state to PENDING");
            return;
        }

        try {
            DeadlockDetector deadlockDetector = DeadlockDetector.getInstance();
            if (deadlockDetector.detectDeadlock()) {
            throw new Exception("Deadlock detected");
            }

            t.execute();

            dao.updateState(t);
            AuditService.recordTransaction(t, "Transaction processed successfully");

        } catch (Exception e) {
            rollbackTransaction(t);
            t.fail("Processing failed: " + e.getMessage());
            try { dao.updateState(t); } catch (Exception ignored) {}
            FailureService failureService = new FailureService(new RecoveryManager());
            failureService.handleFailure(t, e);
            AuditService.recordTransaction(t, "Transaction failed");
        }
    }

    public void rollbackTransaction(Transaction t) {
        t.rollback();
        try { dao.updateState(t); } catch (Exception ignored) {}
        AuditService.recordTransaction(t, "Rollback executed");
    }
}