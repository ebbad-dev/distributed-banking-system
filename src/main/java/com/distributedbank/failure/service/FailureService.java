package com.distributedbank.failure.service;

import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.audit.service.AuditService;
import com.distributedbank.common.exceptions.SystemCrashException;

/**
 * Service that handles failures when they occur
 * Coordinates recovery process
 */
public class FailureService {

    private RecoveryManager recoveryManager;
   

    public FailureService(RecoveryManager recoveryManager) {
        this.recoveryManager = recoveryManager;
       
    }

    /**
     * Handle failure for a transaction
     * Triggers recovery and logging
     */
    public void handleFailure(Transaction transaction, Exception failureException) {
        System.out.println("Failure detected: " + failureException.getMessage());

        // Step 1: Rollback the transaction
        recoveryManager.rollbackTransaction(transaction);

        // Step 2: Recover system state if needed
        if (failureException instanceof SystemCrashException) {
            recoveryManager.recoverSystemState();
        }

        // Step 3: Log the failure (AuditService will handle this)
        AuditService.logFailure(transaction, failureException.getMessage());


        // Step 4: Notify user
        System.out.println("Your amount was not able to transfer. " + failureException.getMessage());
    }
}